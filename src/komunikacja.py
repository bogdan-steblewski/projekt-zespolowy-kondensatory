import time
import math
import uasyncio
import micropython
import bluetooth


def start_bluetooth():
    # Inicjalizacja modułu Bluetooth
    bt = bluetooth.Bluetooth()
    bt.start()

    # Konfiguracja modułu w trybie Classic
    bt.set_mode(bluetooth.BT_MODE_CLASSIC)

    # Ustawienie nazwy urządzenia
    bt.set_device_name("ESP32")

    # Ustawienie PINu dla parowania
    bt.set_pin("1234")

    # Nasłuchiwanie na połączenia przychodzące
    bt.listen()

start_bluetooth()

bt.send("Hello world!")

