package org.delcom.ifs25032springboottelvora.config;

import org.delcom.ifs25032springboottelvora.adapter.storage.FileStorage;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Memetakan /uploads/** ke folder upload (publik, statis). */
public class UploadsResourceConfig implements WebMvcConfigurer {
    private final FileStorage storage;

    public UploadsResourceConfig(FileStorage storage) { this.storage = storage; }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(storage.root().toUri().toString())
                .setCachePeriod(3600);
    }
}
