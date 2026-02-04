package ec.edu.espe.ms_clientes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.*;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Scanner;

@SpringBootApplication
public class ObtenerInfoRed {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
//         SpringApplication.run(ObtenerInfoRed.class, args);
//        System.out.println("--- Iniciando búsqueda de datos de red ---");
//
//        try {
//            InetAddress direccionLocal = InetAddress.getLocalHost();
//
//            String nombreHost = direccionLocal.getHostName();
//
//            String direccionIP = direccionLocal.getHostAddress();
//
//            System.out.println("----------------------------------------");
//            System.out.println("Nombre del Equipo (Host): " + nombreHost);
//            System.out.println("Dirección IP Local      : " + direccionIP);
//            System.out.println("----------------------------------------");
//
//        } catch (UnknownHostException e) {
//            System.err.println("Ocurrió un error al intentar obtener la IP.");
//            e.printStackTrace();
//        }
//
        System.out.println("=== Iniciando escaneo de red del sistema ===");

        try {
            InetAddress infoLocal = InetAddress.getLocalHost();
            System.out.println("HOST (Nombre del equipo): " + infoLocal.getHostName());
        } catch (Exception e) {
            System.err.println("No se pudo obtener el nombre del host.");
        }

        System.out.println("--------------------------------------------");
        System.out.println("Listado de Direcciones IP por Interfaz:");
        System.out.println("--------------------------------------------");

        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

            for (NetworkInterface networkInterface : Collections.list(interfaces)) {

                if (!networkInterface.isUp() || networkInterface.isLoopback()) {
                    continue;
                }

                Enumeration<InetAddress> direcciones = networkInterface.getInetAddresses();

                for (InetAddress direccion : Collections.list(direcciones)) {
                    if (direccion instanceof Inet4Address) {
                        System.out.println("Interfaz : " + networkInterface.getDisplayName());
                        System.out.println("IP       : " + direccion.getHostAddress());
                        System.out.println("---");
                    }
                }
            }

        } catch (SocketException e) {
            System.err.println("Error al acceder a las interfaces de red.");
            e.printStackTrace();
        }
    }
}