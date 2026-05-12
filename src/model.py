"""
src/model.py
------------
Замын загварын тэгшитгэлүүд (Traffic model equations)
Бие даалт 2: Улаанбаатар хотын замын уулзварын түгжрэлийг загварчлах
"""

import numpy as np


def generate_arrivals(lam: float, duration_sec: int, rng=None) -> np.ndarray:
    """
    Пуассоны тархалтаар машины ирэлтийг үүсгэнэ.

    Parameters:
        lam          : float               -- минутад ирэх машины дундаж тоо
        duration_sec : int                 -- хугацаа (секундээр)
        rng          : np.random.Generator -- seed удирдах (None бол шинэ)

    Returns:
        arrivals : np.ndarray -- секунд бүрд ирсэн машины тоо
    """
    if lam < 0:
        raise ValueError("lam (lambda) утга сөрөг байж болохгүй.")
    if duration_sec <= 0:
        raise ValueError("duration_sec эерэг бүхэл тоо байх ёстой.")
    if rng is None:
        rng = np.random.default_rng()
    lam_per_sec = lam / 60.0
    arrivals = rng.poisson(lam_per_sec, size=duration_sec)
    return arrivals


def simulate_intersection(
    lam: float,
    green_sec: int,
    red_sec: int,
    duration_sec: int,
    rng=None,
    capacity_per_sec: int = 1,
) -> tuple:
    """
    Нэг чиглэлийн уулзварын симуляц.

    Parameters:
        lam              : float               -- минутад ирэх машины дундаж тоо
        green_sec        : int                 -- ногоон гэрлийн үргэлжлэх хугацаа (с)
        red_sec          : int                 -- улаан гэрлийн үргэлжлэх хугацаа (с)
        duration_sec     : int                 -- нийт симуляцийн хугацаа (с)
        rng              : np.random.Generator -- санамсаргүй тоо үүсгэгч
        capacity_per_sec : int                 -- ногоон гэрлээр нэг секундэд нэвтрэх машины тоо

    Returns:
        queue_log  : np.ndarray -- секунд бүрийн дарааллын урт
        wait_times : list       -- машин бүрийн ойролцоо хүлээлтийн хугацаа (с)
    """
    if lam < 0:
        raise ValueError("lam утга сөрөг байж болохгүй.")
    if green_sec <= 0 or red_sec <= 0:
        raise ValueError("green_sec болон red_sec эерэг байх ёстой.")
    if capacity_per_sec <= 0:
        raise ValueError("capacity_per_sec эерэг байх ёстой.")

    arrivals = generate_arrivals(lam, duration_sec, rng)
    cycle = green_sec + red_sec
    queue = 0
    queue_log = np.zeros(duration_sec, dtype=int)
    wait_times = []

    for t in range(duration_sec):
        queue += arrivals[t]
        phase = t % cycle
        # Ногоон гэрлийн үед дарааллаас capacity_per_sec машин нэвтрэх
        if phase < green_sec and queue > 0:
            released = min(capacity_per_sec, queue)
            for _ in range(released):
                wait_times.append(queue)  # ойролцоо хүлээлт (дарааллын урт)
            queue -= released
        queue_log[t] = queue

    return queue_log, wait_times
