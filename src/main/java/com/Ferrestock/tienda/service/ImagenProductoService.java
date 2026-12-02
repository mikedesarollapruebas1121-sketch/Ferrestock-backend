package com.Ferrestock.tienda.service;

import java.nio.file.*;
import java.io.IOException;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.awt.Color;

@Service
public class ImagenProductoService {

    private final Path carpeta = Paths.get(
        System.getProperty("user.home"), "ferrestock", "imagenes"
    );

    public void guardar(Integer id, MultipartFile archivo) throws IOException {

        if (archivo.isEmpty() || archivo.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Imagen inválida o superior a 5 MB"
            );
        }

        BufferedImage imagen = ImageIO.read(archivo.getInputStream());

        if (imagen == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Formato de imagen inválido"
            );
        }

        Files.createDirectories(carpeta);

        BufferedImage resultado = new BufferedImage(
            imagen.getWidth(), imagen.getHeight(),
            BufferedImage.TYPE_INT_RGB
        );

        var graficos = resultado.createGraphics();

            graficos.setColor(Color.WHITE);
            graficos.fillRect(0, 0, resultado.getWidth(), resultado.getHeight());

            graficos.drawImage(imagen, 0, 0, null);
            graficos.dispose();

        ImageIO.write(resultado, "jpg",
            carpeta.resolve(id + ".jpg").toFile());
    }

    public Path obtener(Integer id) {
        return carpeta.resolve(id + ".jpg");
    }
}