import time


def capacitance(start, measurement_adc, reference_adc, timeout_us=None):
    if timeout_us is None:
        timeout_us = 1000000  # 1 second
    while time.ticks_diff(time.ticks_us(), start) < timeout_us:
        measured_voltage = measurement_adc.read_uv()
        reference_voltage = reference_adc.read_uv()
        if measured_voltage >= reference_voltage:
            return time.ticks_us()
    return None


def esr(adc, no_of_measurements=250):
    measurements = [(adc.read_uv(), time.ticks_us()) for _ in range(no_of_measurements)]
    return measurements
