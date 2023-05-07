import time
import math
import uasyncio
import micropython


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
        if current_voltage > reference_voltage:
            return time.ticks_ms()
        await uasyncio.sleep_ms(1)
