"""
tests/test_model.py
-------------------
Бичил шалгалт (Unit tests) — unittest ашиглан
Ажиллуулах: python -m unittest discover -v tests/
"""

import unittest
import sys
import os
sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))

import numpy as np
from src.model import generate_arrivals, simulate_intersection


class TestGenerateArrivals(unittest.TestCase):

    def test_arrivals_shape(self):
        """Гаралтын урт duration_sec-тэй тэнцүү байна."""
        rng = np.random.default_rng(42)
        arr = generate_arrivals(15, 3600, rng)
        self.assertEqual(len(arr), 3600)

    def test_arrivals_mean(self):
        """Дундаж нь lambda/60-д ойрхон байна."""
        rng = np.random.default_rng(42)
        arr = generate_arrivals(15, 36000, rng)
        self.assertAlmostEqual(arr.mean(), 15 / 60, delta=0.02)

    def test_zero_lambda(self):
        """lambda=0 бол машин ирэхгүй."""
        rng = np.random.default_rng(0)
        arr = generate_arrivals(0, 3600, rng)
        self.assertTrue(np.all(arr == 0))

    def test_arrivals_nonnegative(self):
        """Ирэх машины тоо сөрөг байж болохгүй."""
        rng = np.random.default_rng(99)
        arr = generate_arrivals(20, 3600, rng)
        self.assertTrue(np.all(arr >= 0))

    def test_negative_lambda_raises(self):
        """Сөрөг lambda ValueError өгөх ёстой."""
        with self.assertRaises(ValueError):
            generate_arrivals(-5, 3600)

    def test_invalid_duration_raises(self):
        """duration_sec=0 ValueError өгөх ёстой."""
        with self.assertRaises(ValueError):
            generate_arrivals(15, 0)


class TestSimulateIntersection(unittest.TestCase):

    def test_queue_never_negative(self):
        """Дараалал хэзээ ч сөрөг болохгүй."""
        rng = np.random.default_rng(42)
        q, _ = simulate_intersection(15, 40, 50, 3600, rng)
        self.assertTrue(np.all(q >= 0))

    def test_longer_green_less_queue(self):
        """Ногоон гэрэл урт бол дараалал богино байна."""
        rng1 = np.random.default_rng(42)
        rng2 = np.random.default_rng(42)
        q_short, _ = simulate_intersection(15, 30, 60, 3600, rng1)
        q_long,  _ = simulate_intersection(15, 60, 30, 3600, rng2)
        self.assertLess(q_long.mean(), q_short.mean())

    def test_high_lambda_longer_queue(self):
        """Lambda ихсэхэд дараалал уртасна."""
        rng1 = np.random.default_rng(42)
        rng2 = np.random.default_rng(42)
        q_low,  _ = simulate_intersection(10, 40, 50, 3600, rng1)
        q_high, _ = simulate_intersection(25, 40, 50, 3600, rng2)
        self.assertGreater(q_high.mean(), q_low.mean())

    def test_reproducibility(self):
        """Ижил seed → ижил үр дүн."""
        rng1 = np.random.default_rng(123)
        rng2 = np.random.default_rng(123)
        q1, _ = simulate_intersection(15, 40, 50, 3600, rng1)
        q2, _ = simulate_intersection(15, 40, 50, 3600, rng2)
        np.testing.assert_array_equal(q1, q2)

    def test_queue_output_length(self):
        """queue_log урт duration_sec-тэй тэнцүү."""
        rng = np.random.default_rng(7)
        q, _ = simulate_intersection(15, 40, 50, 1800, rng)
        self.assertEqual(len(q), 1800)

    def test_zero_lambda_queue_zero(self):
        """lambda=0 үед дараалал үүсэхгүй."""
        rng = np.random.default_rng(7)
        q, waits = simulate_intersection(0, 40, 50, 3600, rng)
        self.assertEqual(q.sum(), 0)
        self.assertEqual(len(waits), 0)

    def test_invalid_green_raises(self):
        """green_sec=0 ValueError өгөх ёстой."""
        with self.assertRaises(ValueError):
            simulate_intersection(15, 0, 50, 3600)

    def test_capacity_per_sec(self):
        """capacity_per_sec=2 бол дундаж дараалал богино байна."""
        rng1 = np.random.default_rng(42)
        rng2 = np.random.default_rng(42)
        q1, _ = simulate_intersection(20, 40, 50, 3600, rng1, capacity_per_sec=1)
        q2, _ = simulate_intersection(20, 40, 50, 3600, rng2, capacity_per_sec=2)
        self.assertLess(q2.mean(), q1.mean())


if __name__ == "__main__":
    unittest.main(verbosity=2)
