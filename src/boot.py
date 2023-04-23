import time
import math
import uasyncio
import micropython
from machine import Pin
from machine import ADC

CHANNEL_1K      = 1000
CHANNEL_10K     = 10000
CHANNEL_100K    = 100000

vc_vs_ratio     = 0.5 # charge to source voltage ratio

# note: TICKS_MAX = 1073741823; print(time.ticks_add(0, -1))

# PINS
reference_pin = Pin(15)
measurement_pin = Pin(25)
discharge_pin = Pin(26, Pin.IN)
charge_pin_1k = Pin(27, Pin.IN)
charge_pin_10k = Pin(14, Pin.IN)
charge_pin_100k = Pin(12, Pin.IN)

# ADC
reference_adc = ADC(reference_pin, atten=ADC.ATTN_11DB)
measurement_adc = ADC(measurement_pin, atten=ADC.ATTN_11DB)

def get_current_voltage():
    """
        Returns value read from ADC in millivolts [mV].
    """
    return int(measurement_adc.read_uv()/1000)

def get_reference_voltage():
    """
        Returns value read from ADC in millivolts [mV].
    """
    return int(reference_adc.read_uv()/1000)

def discharge():
    print("Discharging")
    charge_pin_1k.init(mode=Pin.IN)
    charge_pin_10k.init(mode=Pin.IN)
    charge_pin_100k.init(mode=Pin.IN)
    discharge_pin.init(mode=Pin.OUT, value=0)
    while(get_current_voltage() > 150):
        time.sleep_ms(1)
    discharge_pin.init(mode=Pin.IN)

def set_charge(channel):
    print(f"Charging with channel: {channel/1000}k")
    if channel == CHANNEL_1K:
        charge_pin_1k.init(mode=Pin.OUT, value=1)
        charge_pin_10k.init(mode=Pin.IN)
        charge_pin_100k.init(mode=Pin.IN)
    elif channel == CHANNEL_10K:
        charge_pin_1k.init(mode=Pin.IN)
        charge_pin_10k.init(mode=Pin.OUT, value=1)
        charge_pin_100k.init(mode=Pin.IN)  
    elif channel == CHANNEL_100K:
        charge_pin_1k.init(mode=Pin.IN)
        charge_pin_10k.init(mode=Pin.IN)
        charge_pin_100k.init(mode=Pin.OUT, value=1)

async def measure():
    print("Measuring")
    while True:
        current_voltage = get_current_voltage()
        reference_voltage = get_reference_voltage()
        if current_voltage > reference_voltage / 2:
            return time.ticks_ms()
        await uasyncio.sleep_ms(1)

async def main():
    channels = [CHANNEL_100K, CHANNEL_10K, CHANNEL_1K]

    for channel in channels:
        discharge()
        start = time.ticks_ms()
        set_charge(channel=channel)
        try:
            stop = await uasyncio.wait_for_ms(measure(), 1000)
        except uasyncio.TimeoutError:
            continue
        delta = time.ticks_diff(stop, start) / 1000
        C = -(delta / (channel * math.log(1 - vc_vs_ratio)))
        break

    discharge()
    print(f'Measured capacitance is {C*1e6:.2f} uF.')

uasyncio.run(main())
