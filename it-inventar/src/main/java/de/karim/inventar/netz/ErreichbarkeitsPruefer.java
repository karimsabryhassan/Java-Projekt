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

    // Wie ein Ping. Ohne Adminrechte schickt Java aber kein ICMP, sondern versucht eine
    // TCP-Verbindung auf Port 7. Deshalb kann das Ergebnis anders sein als bei ping in der Konsole.
    public boolean istErreichbar(IPv4Adresse ip) {
        try {
            return InetAddress.getByName(ip.toString()).isReachable(timeoutMs);
        } catch (IOException e) {
            return false;
        }
    }

    // testet ob ein Port offen ist, z.B. 22 (SSH) oder 3389 (RDP)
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
