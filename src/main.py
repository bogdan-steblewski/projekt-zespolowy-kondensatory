import time
import math

import measure
import ble_comm

from machine import Pin
from machine import ADC
from machine import freq
from machine import PWM

freq(240000000)

FAILED_TO_DUMP_DATA_TRY_LOWERING_CHUNK_SIZE = 849032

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
esr_pwm_pin = Pin(13)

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
    esr_pwm_pin.init(mode=Pin.IN)
    discharge_pin.init(mode=Pin.OUT, value=0)
    while measurement_adc.read_uv() > 128000:
        time.sleep_ms(1)
    discharge_pin.init(mode=Pin.IN)


def set_charge(channel):
    print(f"Charging with channel: {channel / 1000}k")
    if channel == CHANNEL_1K:
        charge_pin_1k.init(mode=Pin.OUT, value=1)


def dump_to_file(data: list, file_name='esr_dump.csv', chunk_size=100):
    with open(file_name, 'w') as f:
        if len(data) % chunk_size != 0:
            data = data[:-(len(data) % chunk_size)]
        intervals = len(data) // chunk_size
        try:
            for i in range(intervals):
                f.write(";".join([str(item // 1000) for item in data[i * chunk_size:i * chunk_size + chunk_size]]))
                if i < intervals - 1:
                    f.write(";")
        except MemoryError:
            return FAILED_TO_DUMP_DATA_TRY_LOWERING_CHUNK_SIZE

        return 0


def calculate_quantile(data, q):
    sorted_data = sorted(data)
    index = (len(sorted_data) - 1) * q
    lower = int(index)
    upper = lower + 1
    fraction = index - lower

    if upper >= len(sorted_data):
        return sorted_data[lower]
    else:
        return sorted_data[lower] * (1 - fraction) + sorted_data[upper] * fraction


def main():
    print("Ready to start")
    action = WAIT

    while action == WAIT:
        if ble_comm.message == "MEASURE CAP":
            ble_comm.message = ""
            print('MIERZE POJ')
            ble.send('MIERZE POJ')
            action = CAPACITANCE
        elif ble_comm.message == "MEASURE ESR":
            ble_comm.message = ""
            print('MIERZE ESR')
            ble.send('MIERZE ESR')
            action = ESR
        elif start_capacitance_pin.value() == 0:
            action = CAPACITANCE
        elif start_esr_pin.value() == 0:
            action = ESR
        time.sleep_ms(100)

    # measure capacitance
    channel = CHANNEL_1K
    if action == CAPACITANCE:
        print("Measuring capacitance")
        timeout_us = 10000000  # 1 second
        stop = None
        discharge()
        set_charge(channel)
        start = time.ticks_us()
        while time.ticks_diff(time.ticks_us(), start) < timeout_us:
            measured_voltage = measurement_adc.read_uv()
            reference_voltage = reference_adc.read_uv()
            if measured_voltage >= reference_voltage:
                stop = time.ticks_us()
                break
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
        V = 3.32 # measured with voltmeter
        Z = 25 # impedance verified empirically
        esr_datapoints = 10000
        freq = 200000
        duty = 512
        print("Measuring ESR")
        discharge()
        esr_pwm = PWM(esr_pwm_pin, freq=freq, duty=duty)
        start_esr = time.ticks_us()
        esr_values = [measurement_adc.read_uv() for _ in range(esr_datapoints)]
        end_esr = time.ticks_us()
        esr_pwm.deinit()
        discharge()
        delta_esr_time = end_esr - start_esr
        print(f'Collected {esr_datapoints} in {delta_esr_time} us.')
        dump_to_file(esr_values)

        quantile_1 = calculate_quantile(esr_values[-1000:], 0.15)
        quantile_2 = calculate_quantile(esr_values[-1000:], 0.85)
        v_diff = (quantile_2 - quantile_1) / 1000 / 1000  # save in Volts

        esr_value = (Z * v_diff) / (V - v_diff)

        print(f'Diff: {v_diff} V')
        print(f'ESR: {esr_value} \u03A9')


if __name__ == '__main__':
    main()
