import uasyncio
import time

import utils

async def measure(measurement_adc, reference_adc):
    print("Measuring")
    while True:
        current_voltage = utils.get_voltage(measurement_adc)
        reference_voltage = utils.get_voltage(reference_adc)
        if current_voltage >= reference_voltage:
            stop = time.ticks_us()
            return stop, current_voltage, reference_voltage
        await uasyncio.sleep_ms(1)
