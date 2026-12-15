package com.secquest.http;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Entrega o manifesto do PWA com o tipo correto (application/manifest+json).
 * Para arquivos estáticos o Spring não conhece a extensão .webmanifest e responderia octet-stream.
 * Só existe quando a tela está empacotada (perfil empacotar); sem ela, responde 404.
 */
@RestController
public class ManifestoController {

    private static final MediaType TIPO = MediaType.parseMediaType("application/manifest+json");

    @GetMapping("/manifest.webmanifest")
    public ResponseEntity<Resource> manifesto() {
        Resource arquivo = new ClassPathResource("static/manifest.webmanifest");
        if (!arquivo.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(TIPO).cacheControl(CacheControl.noCache()).body(arquivo);
    }
}
