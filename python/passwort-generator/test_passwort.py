import unittest

from passwort import SONDERZEICHEN, bewerten, entropie_bits, generieren


class PasswortTest(unittest.TestCase):
    def test_laenge_und_zeichengruppen(self):
        for _ in range(50):
            passwort = generieren(12)
            self.assertEqual(len(passwort), 12)
            self.assertTrue(any(z.islower() for z in passwort))
            self.assertTrue(any(z.isupper() for z in passwort))
            self.assertTrue(any(z.isdigit() for z in passwort))
            self.assertTrue(any(z in SONDERZEICHEN for z in passwort))

    def test_ohne_sonderzeichen(self):
        self.assertTrue(generieren(20, sonderzeichen=False).isalnum())

    def test_zu_kurz(self):
        with self.assertRaises(ValueError):
            generieren(3)

    def test_bewertung(self):
        self.assertEqual(bewerten("abc"), "schwach")
        self.assertEqual(bewerten("Sommer2026"), "mittel")
        self.assertEqual(bewerten(generieren(16)), "stark")
        self.assertEqual(entropie_bits(""), 0.0)


if __name__ == "__main__":
    unittest.main()
