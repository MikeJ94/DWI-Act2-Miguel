//C. El Servicio (Lógica + RabbitMQ)
package com.inventario.ms_operador.service;

import com.inventario.ms_operador.model.Product;
import com.inventario.ms_operador.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;
    private final StreamBridge streamBridge; // Envía mensajes a RabbitMQ

    public Product guardarProducto(Product producto) {
        // 1. Persistencia en base de datos
        Product guardado = repository.save(producto);
        log.info("Producto guardado con ID: {}", guardado.getId());
        
        // 2. Emisión de mensaje a RabbitMQ usando tu binding del yml
        boolean enviado = streamBridge.send("stock-updates-out", guardado);

        // Añade esta línea para verificar la base de datos actual:
        //log.info("Total de productos en DB ahora: {}", repository.count());
        //boolean enviado = true; // Forzamos esto para que el código compile y no dé error abajo
    
        if (enviado) {
            log.info("Notificación enviada a RabbitMQ exitosamente");
        } else {
            log.error("Falló el envío a RabbitMQ");
        }

        /* if (enviado) {
        log.info("Simulación: Notificación enviada exitosamente");
        } */
        
        return guardado;
    }

    public List<Product> listarTodos() {
        return repository.findAll();
    }
}