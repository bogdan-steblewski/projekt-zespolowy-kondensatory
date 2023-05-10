import time


def get_voltage(adc):
    """
        Returns value read from ADC in millivolts [mV].
    """
    return int(adc.read_uv() / 1000)


def wait_pin_change(pin):
    # wait for pin to change value
    # it needs to be stable for a continuous 20ms
    cur_value = pin.value()
    active = 0
    while active < 20:
        if pin.value() != cur_value:
            active += 1
        else:
            active = 0
        time.sleep_ms(1)
