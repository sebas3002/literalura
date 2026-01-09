package com.alura.literalura.principal;

import com.alura.literalura.model.*;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.service.ConsumoAPI;
import com.alura.literalura.service.ConvierteDatos;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private final String URL_BASE = "https://gutendex.com/books/?search=";
    private ConvierteDatos conversor = new ConvierteDatos();

    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                                  
                    0 - Salir
                    """;
            System.out.println(menu);
            try {
                opcion = teclado.nextInt();
                teclado.nextLine();
            } catch (Exception e) {
                System.out.println("Opción inválida");
                teclado.nextLine();
                continue;
            }

            switch (opcion) {
                case 1:
                    buscarLibroWeb();
                    break;
                case 2:
                    listarLibrosRegistrados();
                    break;
                case 3:
                    listarAutoresRegistrados();
                    break;
                case 4:
                    listarAutoresVivosEnAno();
                    break;
                case 5:
                    listarLibrosPorIdioma();
                    break;
                case 0:
                    System.out.println("Cerrando la aplicación...");
                    break;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private void buscarLibroWeb() {
        System.out.println("Ingrese el nombre del libro que desea buscar:");
        var tituloLibro = teclado.nextLine();
        var json = consumoApi.obtenerDatos(URL_BASE + tituloLibro.replace(" ", "+"));
        var datosBusqueda = conversor.obtenerDatos(json, Datos.class);

        Optional<DatosLibro> libroBuscado = datosBusqueda.resultados().stream()
                .filter(l -> l.titulo().toUpperCase().contains(tituloLibro.toUpperCase()))
                .findFirst();

        if (libroBuscado.isPresent()){
            var datosLibro = libroBuscado.get();
            try{
                DatosAutor datosAutor = datosLibro.autor().get(0);
                Autor autor = autorRepository.findByNombre(datosAutor.nombre())
                        .orElseGet(() -> autorRepository.save(new Autor(datosAutor)));

                Libro libro = new Libro(datosLibro);
                libro.setAutor(autor);
                libroRepository.save(libro);

                System.out.println("\n ¡Libro Guardado Exitosamente!");
                System.out.println(libro);
            } catch (Exception e){
                System.out.println("Error: "+ e.getMessage());
            }
        } else {
            System.out.println("Libro no encontrado");
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        libros.stream()
                .sorted(Comparator.comparing(Libro::getTitulo))
                .forEach(System.out::println);
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        autores.stream()
                .sorted(Comparator.comparing(Autor::getNombre))
                .forEach(System.out::println);
    }

    private void listarAutoresVivosEnAno() {
        System.out.println("Ingrese el año que desea consultar:");
        try {
            var anio = teclado.nextInt();
            teclado.nextLine();

            List<Autor> autores = autorRepository.findAll();

            List<Autor> autoresVivos = autores.stream()
                    .filter(a -> a.getFechaDeNacimiento() != null && a.getFechaDeNacimiento() <= anio &&
                            (a.getFechaDeFallecimiento() == null || a.getFechaDeFallecimiento() >= anio))
                    .toList();

            if (autoresVivos.isEmpty()) {
                System.out.println("No se encontraron autores vivos en el año " + anio);
            } else {
                System.out.println("--- Autores vivos en el año " + anio + " ---");
                autoresVivos.forEach(System.out::println);
            }
        } catch (Exception e) {
            System.out.println("Año no válido.");
            teclado.nextLine();
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("""
                Ingrese el idioma para buscar los libros:
                es - español
                en - inglés
                fr - francés
                pt - portugués
                """);
        var idioma = teclado.nextLine();

        List<Libro> libros = libroRepository.findByIdiomasContains(idioma);

        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros en ese idioma registrados.");
        } else {
            System.out.println("--- Libros encontrados ---");
            libros.forEach(System.out::println);
        }
    }
}