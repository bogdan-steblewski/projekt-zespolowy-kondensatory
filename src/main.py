import time
import math
import uasyncio
from machine import Pin
from machine import ADC
from machine import freq

import utils
import capacitance

freq(160000000)

CHANNEL_1K = 1004

vc_vs_ratio = 0.5  # charge to source voltage ratio

# PINS
"""
discharge_pin is set to OPEN_DRAIN mode. Open-drain output works in the following way: 
- if the output value is set to 0 the pin is active at a low level; 
- if the output value is 1 the pin is in a high-impedance state. 
"""
reference_pin = Pin(15)
measurement_pin = Pin(25)
discharge_pin = Pin(26, Pin.OUT, value=0)
charge_pin_1k = Pin(27, Pin.IN)
start_pin = Pin(21, Pin.IN, Pin.PULL_UP)

# ADC
reference_adc = ADC(reference_pin, atten=ADC.ATTN_11DB)
measurement_adc = ADC(measurement_pin, atten=ADC.ATTN_11DB)


def discharge():
    print("Discharging")
    charge_pin_1k.init(mode=Pin.IN)
    discharge_pin.init(mode=Pin.OUT, value=0)
    while (utils.get_voltage(measurement_adc) > 150):
        time.sleep_ms(1)
    discharge_pin.init(mode=Pin.IN)


def set_charge(channel):
    print(f"Charging with channel: {channel / 1000}k")
    if channel == CHANNEL_1K:
        charge_pin_1k.init(mode=Pin.OUT, value=1)


async def main():
    print("Ready to start")
    while True:
        utils.wait_pin_change(start_pin)
        break
    channels = [CHANNEL_1K]
    C = None
    for channel in channels:
        discharge()
        set_charge(channel=channel)
        start = time.ticks_us()
        try:
            stop, current_voltage, reference_voltage = await uasyncio.wait_for_ms(
                capacitance.measure(measurement_adc, reference_adc), 1000)
        except uasyncio.TimeoutError:  # Mandatory error trapping
            continue
        delta = time.ticks_diff(stop, start) / 1000 / 1000  # save in seconds
        print(f"Delta is {delta}")
        print(f"current_voltage is {current_voltage}")
        print(f"reference_voltage is {reference_voltage}")
        C = -(delta / (channel * math.log(1 - vc_vs_ratio)))
        break

    discharge()
    if C:
        print(f'Measured capacitance is {C * 1e6:.2f} uF.')
    else:
        print("Failed to measure capacitance")

