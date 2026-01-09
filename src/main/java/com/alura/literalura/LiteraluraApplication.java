package com.alura.literalura;

import com.alura.literalura.model.Datos;
import com.alura.literalura.service.ConvierteDatos;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LiteraluraApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(LiteraluraApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		var consumoApi = new com.alura.literalura.service.ConsumoAPI();
		var json = consumoApi.obtenerDatos("https://gutendex.com/books/?search=don+quijote");

		var conversor = new ConvierteDatos();
		var datos = conversor.obtenerDatos(json, Datos.class);

		System.out.println("Resultado convertido");
		System.out.println(datos);

	}
}