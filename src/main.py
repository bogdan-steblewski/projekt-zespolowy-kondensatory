import time
import math
import uasyncio
import micropython

from pomiar import discharge 
from pomiar import set_charge
from pomiar import measure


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