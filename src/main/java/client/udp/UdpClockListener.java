package client.udp;

import java.net.*;
import java.time.*;
import java.util.Scanner;

public class UdpClockListener {
    public static String requestStartTime(String serverHost, String name, int offset) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress addr = InetAddress.getByName(serverHost);
        String msg = name + ";" + offset;
        byte[] out = msg.getBytes();
        DatagramPacket packet = new DatagramPacket(out, out.length, addr, 9876);
        socket.send(packet);
        byte[] buf = new byte[512];
        DatagramPacket resp = new DatagramPacket(buf, buf.length);
        socket.receive(resp);
        String s = new String(resp.getData(), 0, resp.getLength());
        socket.close();
        return s;
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Server host (ex: localhost): ");
        String host = sc.nextLine().trim();
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("UTC offset (ex: 1): ");
        int offset = Integer.parseInt(sc.nextLine().trim());
        String res = requestStartTime(host, name, offset);
        System.out.println("Server -> " + res);
    }
}
