package tasks.soap;

import jakarta.xml.ws.Endpoint;

public class SoapServer {
    public static void main(String[] args) throws InterruptedException {
        String address = "http://localhost:8081/tasks";
        Endpoint.publish(address, new TaskSoapService());
        System.out.println("SOAP service: " + address + "  (WSDL: " + address + "?wsdl)");
        Thread.currentThread().join();
    }
}
