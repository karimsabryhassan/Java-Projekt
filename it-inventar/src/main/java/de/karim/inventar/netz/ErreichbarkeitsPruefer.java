package de.karim.inventar.netz;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;

/** Prüft, ob ein Gerät im Netz antwortet. */
public class ErreichbarkeitsPruefer {

    private final int timeoutMs;

    public ErreichbarkeitsPruefer(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    /**
     * Ping-ähnliche Prüfung. Hinweis: Ohne Administratorrechte nutzt Java statt ICMP
     * einen TCP-Verbindungsversuch auf Port 7, das Ergebnis kann daher von "ping" abweichen.
     */
    public boolean istErreichbar(IPv4Adresse ip) {
        try {
            return InetAddress.getByName(ip.toString()).isReachable(timeoutMs);
        } catch (IOException e) {
            return false;
        }
    }

    /** Prüft, ob ein einzelner TCP-Port Verbindungen annimmt (z. B. 22 für SSH, 3389 für RDP). */
    public boolean istPortOffen(IPv4Adresse ip, int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port muss zwischen 1 und 65535 liegen.");
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(ip.toString(), port), timeoutMs);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
