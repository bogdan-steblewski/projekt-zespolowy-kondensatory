
import micropython
from machine import Pin
from machine import ADC

CHANNEL_1K      = 1000
CHANNEL_10K     = 10000
CHANNEL_100K    = 100000

vc_vs_ratio     = 0.5 # charge to source voltage ratio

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

