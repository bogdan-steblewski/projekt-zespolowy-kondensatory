import time
import math
from machine import Pin
from machine import ADC
from machine import freq

import measure
import ble_comm

freq(240000000)

CHANNEL_1K = 1004

vc_vs_ratio = 0.5  # charge to source voltage ratio

ble_comm.message = ""
led = Pin(2, Pin.OUT)
but = Pin(0, Pin.IN)
ble = ble_comm.ESP32_BLE("ESP32")

# PINS
reference_pin = Pin(15)
measurement_pin = Pin(25)
discharge_pin = Pin(26, Pin.OUT, value=0)
charge_pin_1k = Pin(27, Pin.IN)
start_capacitance_pin = Pin(21, Pin.IN, Pin.PULL_UP)
start_esr_pin = Pin(22, Pin.IN, Pin.PULL_UP)

# ADC
reference_adc = ADC(reference_pin, atten=ADC.ATTN_11DB)
measurement_adc = ADC(measurement_pin, atten=ADC.ATTN_11DB)

# Actions
WAIT = 0
CAPACITANCE = 1
ESR = 2


def discharge():
    print("Discharging")
    charge_pin_1k.init(mode=Pin.IN)
    discharge_pin.init(mode=Pin.OUT, value=0)
    while measurement_adc.read_uv() > 128000:
        time.sleep_ms(1)
    discharge_pin.init(mode=Pin.IN)


def set_charge(channel):
    print(f"Charging with channel: {channel / 1000}k")
    if channel == CHANNEL_1K:
        charge_pin_1k.init(mode=Pin.OUT, value=1)


def main():
    while True:
        print("Ready to start")
        action = WAIT
        while True:
            if ble_comm.message == "MEASURE CAP":
                ble_comm.message = ""
                print('MIERZE POJ')
                ble.send('MIERZE POJ')
                action = CAPACITANCE
                break
            if ble_comm.message == "MEASURE ESR":
                ble_comm.message = ""
                print('MIERZE ESR')
                ble.send('MIERZE ESR')
                action = ESR
                break
            

        while action == WAIT:
            if start_capacitance_pin.value() == 0:
                action = CAPACITANCE
            elif start_esr_pin.value() == 0:
                action = ESR
            time.sleep_ms(100)

        channel = CHANNEL_1K

        # measure capacitance
        if action == CAPACITANCE:
            print("Measuring capacitance")
            discharge()
            set_charge(channel)
            start = time.ticks_us()
            stop = measure.capacitance(start, measurement_adc, reference_adc)
            discharge()
            if stop is not None:
                delta = time.ticks_diff(stop, start) / 1000 / 1000  # save in seconds
                C = -(delta / (channel * math.log(1 - vc_vs_ratio)))
                print(f'Measured capacitance is {C * 1e6:.2f} uF.')
                ble.send(f'Measured capacitance is {C * 1e6:.2f} uF.')
            else:
                print("Failed to measure capacitance")
                ble.send("Failed to measure capacitance")

        # measure ESR
        if action == ESR:
            print("Measuring ESR")
            discharge()
            set_charge(channel)
            measurements = measure.esr(measurement_adc)
            discharge()
            for i, item in enumerate(measurements):
                print(f"Measurement {i}: {item}")
            print(time.ticks_diff(measurements[-1][1], measurements[0][1]) / 1000 / 1000)  # save in seconds


if __name__ == '__main__':
    main()
