import unittest

from log_analyse import auswerten, verdaechtige_ips

ZEILEN = [
    "Nov 16 08:01:12 srv01 sshd[1]: Failed password for root from 203.0.113.5 port 1 ssh2",
    "Nov 16 08:01:15 srv01 sshd[1]: Failed password for invalid user admin from 203.0.113.5 port 1 ssh2",
    "Nov 16 08:02:00 srv01 sshd[2]: Failed password for root from 198.51.100.7 port 2 ssh2",
    "Nov 16 08:15:02 srv01 sshd[3]: Accepted password for karim from 192.168.10.20 port 3 ssh2",
    "Nov 16 08:16:00 srv01 cron[4]: irgendeine andere Zeile",
]


class LogAnalyseTest(unittest.TestCase):
    def test_zaehlt_fehlversuche(self):
        pro_ip, pro_benutzer, erfolgreich = auswerten(ZEILEN)
        self.assertEqual(pro_ip["203.0.113.5"], 2)
        self.assertEqual(pro_benutzer["root"], 2)
        self.assertEqual(pro_benutzer["admin"], 1)
        self.assertEqual(erfolgreich, [("karim", "192.168.10.20")])

    def test_schwelle_filtert(self):
        pro_ip, _, _ = auswerten(ZEILEN)
        self.assertEqual(verdaechtige_ips(pro_ip, 2), [("203.0.113.5", 2)])
        self.assertEqual(verdaechtige_ips(pro_ip, 5), [])


if __name__ == "__main__":
    unittest.main()
