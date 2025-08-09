package com.aluracursos.literalura.principal;

import com.aluracursos.literalura.model.*;
import com.aluracursos.literalura.repository.AutorRepository;
import com.aluracursos.literalura.repository.LibroRepository;
import com.aluracursos.literalura.service.ConsumoAPI;
import com.aluracursos.literalura.service.ConvierteDatos;

import java.util.*;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoApi;
    private ConvierteDatos conversor = new ConvierteDatos();
    private LibroRepository libroRepository;
    private AutorRepository autorRepository;
    private Optional<Libro> libroBuscado;

    public Principal(AutorRepository autorRepository, LibroRepository libroRepository, ConsumoAPI consumoApi) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.consumoApi = consumoApi;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0){
            var menu = """
            
            Selecciona una opción del menú:
            1 - Buscar libro desde la web (Gutendex)
            2 - Mostrar todos los libros (BD)
            3 - Buscar libro por título (BD)
            4 - Mostrar estadísticas de descargas (BD)
            5 - Mostrar todos los autores (BD)
            6 - Mostrar autores vivos en un año determinado (BD)
            7 - Buscar libros por idioma (BD)
            8 - Mostrar Top 10 libros más descargados (BD)
            9 - Buscar autor por nombre (BD)
            0 - Salir de la aplicación
            """;

            System.out.println(menu);
            try {
                opcion = teclado.nextInt();
                teclado.nextLine();
            } catch (InputMismatchException e) {
                teclado.nextLine();
                System.out.println("Entrada inválida, por favor ingresa un número.");
                continue;
            }

            try {
                switch (opcion){
                    case 1:
                        buscarLibroPorTituloWeb();
                        break;
                    case 2:
                        listarLibrosRegistrados();
                        break;
                    case 3:
                        buscarLibroPorTitulo();
                        break;
                    case 4:
                        mostrarEstadisticasDescargas();
                        break;
                    case 5:
                        listarAutoresRegistrados();
                        break;
                    case 6:
                        listarAutoresVivosEnUnDeterminadoAño();
                        break;
                    case 7:
                        listarLibrosPorIdioma();
                        break;
                    case 8:
                        top10LibrosMasDescargadosBaseDatosLocal();
                        break;
                    case 9:
                        ConsultarAutorPorNombre();
                        break;
                    case 0:
                        System.out.println("Cerrando la aplicación...");
                        break;
                    default:
                        System.out.println("Opción inválida");
                }
            } catch (Exception e) {
                System.out.println("Ocurrió un error inesperado: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void mostrarEstadisticasDescargas() {
        var estadisticas = libroRepository.findAll().stream()
                .mapToInt(Libro::getNumeroDescargas)
                .summaryStatistics();

        System.out.println("Estadísticas de descargas:");
        System.out.println("Total de libros: " + estadisticas.getCount());
        System.out.println("Descargas máximas: " + estadisticas.getMax());
        System.out.println("Descargas mínimas: " + estadisticas.getMin());
        System.out.println("Descargas promedio: " + estadisticas.getAverage());
    }

    private void buscarLibroPorTitulo() {
        System.out.print("Escribe el nombre del libro que deseas buscar: ");
        var nombreLibro = teclado.nextLine();
        libroBuscado = libroRepository.findByTituloContainsIgnoreCase(nombreLibro);

        if (libroBuscado.isPresent()) {
            Libro libro = libroBuscado.get();
            System.out.println("\nEl libro buscado es:");
            System.out.println("Título        : " + libro.getTitulo());
            System.out.println("Autor         : " + libro.getNombreAutor());
            System.out.println("Idiomas       : " + obtenerNombresIdiomas(libro.getIdiomas()));
            System.out.println("Descargas     : " + libro.getNumeroDescargas() + "\n");
        } else {
            System.out.println("Libro no encontrado.\n");
        }
    }

    private String obtenerNombresIdiomas(String idiomas) {
        if (idiomas == null || idiomas.isBlank()) return "Desconocido";

        String[] codigos = idiomas.split(",");
        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < codigos.length; i++) {
            String codigo = codigos[i].trim().toLowerCase();
            String nombreIdioma = switch (codigo) {
                case "es" -> "Español";
                case "en" -> "Inglés";
                case "fr" -> "Francés";
                case "pt" -> "Portugués";
                default -> codigo;
            };

            resultado.append(nombreIdioma);
            if (i < codigos.length - 1) resultado.append(", ");
        }

        return resultado.toString();
    }

    private Datos obtenerDatosDesdeApi(String nombreLibro) {
        try {
            System.out.println("Buscando en la API, por favor espera...");
            var json = consumoApi.obtenerDatosPorTitulo(nombreLibro);
            return conversor.obtenerDatos(json, Datos.class);
        } catch (Exception e) {
            System.out.println("Error al obtener datos desde la API: " + e.getMessage());
            return new Datos(Collections.emptyList());
        }
    }

    private Libro crearLibro(DatosLibro datosLibro, Autor autor) {
        try {
            Libro libro = new Libro(datosLibro, autor);
            return libroRepository.save(libro);
        } catch (Exception e) {
            System.out.println("Error al guardar el libro en la base de datos: " + e.getMessage());
            return null;
        }
    }

    private void buscarLibroPorTituloWeb() {
        try {
            System.out.print("Escribe el nombre del libro qué deseas consultar: ");
            String nombreLibro = teclado.nextLine();
            Datos datos = obtenerDatosDesdeApi(nombreLibro);

            if (!datos.resultados().isEmpty()) {
                DatosLibro datosLibro = datos.resultados().get(0);
                DatosAutor datosAutor = datosLibro.autor().get(0);

                Libro libroDb = libroRepository.findByTitulo(datosLibro.titulo());

                if (libroDb != null) {
                    System.out.println("Libro encontrado en base de datos local. Actualizando información...");

                    libroDb.setNumeroDescargas(datosLibro.numeroDeDescargas());
                    libroDb.setIdiomas(String.join(", ", datosLibro.idiomas()));
                    libroRepository.save(libroDb);

                    System.out.println("\nLibro encontrado y actualizado en la base de datos local:\n");
                    System.out.println(libroDb);
                    return;
                }

                Autor autorDb = autorRepository.findByNombreIgnoreCase(datosAutor.nombre());
                Autor autor = (autorDb != null) ? autorDb : autorRepository.save(new Autor(datosAutor));
                Libro libro = crearLibro(datosLibro, autor);

                if (libro != null) {
                    System.out.println("\nLibro obtenido de la API y guardado en la base de datos:\n");
                    System.out.println(libro);
                } else {
                    System.out.println("No se pudo guardar el libro.");
                }

            } else {
                System.out.println("\nNo se encontró ningún libro con ese título.\n");
            }
        } catch (Exception e) {
            System.out.println("Error durante la búsqueda del libro: " + e.getMessage());
        }
    }

    private void listarLibrosRegistrados() {
        try {
            List<Libro> librosRegistrados = libroRepository.findAll();

            if (librosRegistrados.isEmpty()) {
                System.out.println("\nNo hay libros registrados en la base de datos.\n");
                return;
            }

            System.out.println("\nLibros registrados en la base de datos:\n");

            librosRegistrados.stream()
                    .sorted(Comparator.comparing(libro -> libro.getAutor().getNombre()))
                    .forEach(libro -> System.out.println(
                            "- \"" + libro.getTitulo() + "\" de " + libro.getAutor().getNombre() +
                                    " (" + libro.getNumeroDescargas() + " descargas)"+
                                    " Idioma: " + obtenerNombresIdiomas(libro.getIdiomas())
                    ));

            System.out.println();
        } catch (Exception e) {
            System.out.println("Error al listar libros: " + e.getMessage());
        }
    }


    private void listarAutoresRegistrados() {
        try {
            List<Autor> autoresRegistrados = autorRepository.findAll();

            if (autoresRegistrados.isEmpty()) {
                System.out.println("\nNo hay autores registrados en la base de datos.\n");
                return;
            }

            System.out.println("\nAutores registrados en la base de datos:\n");

            autoresRegistrados.stream()
                    .sorted(Comparator.comparing(Autor::getNombre))
                    .forEach(autor -> {
                        String fechaNacimiento = autor.getFechaNacimiento() != null
                                ? autor.getFechaNacimiento().toString()
                                : "Desconocida";

                        String fechaMuerte = autor.getFechaMuerte() != null
                                ? autor.getFechaMuerte().toString()
                                : "Presente";

                        System.out.printf("- %s (%s - %s)%n", autor.getNombre(), fechaNacimiento, fechaMuerte);
                    });

            System.out.println();
        } catch (Exception e) {
            System.out.println("Error al listar autores: " + e.getMessage());
        }
    }

    private void listarAutoresVivosEnUnDeterminadoAño() {
        try {
            System.out.print("Ingrese el año para buscar autores vivos: ");
            int yearQuery = teclado.nextInt();
            teclado.nextLine();

            List<Autor> autoresVivos = autorRepository.autorVivosEnDeterminadoYear(yearQuery);

            if (autoresVivos.isEmpty()) {
                System.out.println("\nNo existen autores vivos en el año " + yearQuery + ".\n");
            } else {
                System.out.println("\nAutores vivos en el año " + yearQuery + ":\n");
                autoresVivos.stream()
                        .sorted(Comparator.comparing(Autor::getNombre))
                        .forEach(autor -> {
                            String fechaNacimiento = autor.getFechaNacimiento() != null
                                    ? autor.getFechaNacimiento().toString()
                                    : "Desconocida";

                            String fechaMuerte = autor.getFechaMuerte() != null
                                    ? autor.getFechaMuerte().toString()
                                    : "Presente";

                            System.out.println("- " + autor.getNombre() + " (" + fechaNacimiento + " - " + fechaMuerte + ")");
                        });
                System.out.println();
            }
        } catch (InputMismatchException e) {
            teclado.nextLine();
            System.out.println("\nEntrada inválida. Por favor, ingrese un año válido en número (Ejemplo: 2025).\n");
        } catch (Exception e) {
            System.out.println("Error al buscar autores vivos: " + e.getMessage());
        }
    }

    private void listarLibrosPorIdioma() {
        try {
            System.out.println("""
            IDIOMAS DISPONIBLES:
            1 - Español
            2 - Inglés
            3 - Francés
            4 - Portugués
            """);

            int opcion = teclado.nextInt();
            teclado.nextLine();

            String idioma;
            String idiomaNombre;

            switch (opcion) {
                case 1 -> { idioma = "es"; idiomaNombre = "Español"; }
                case 2 -> { idioma = "en"; idiomaNombre = "Inglés"; }
                case 3 -> { idioma = "fr"; idiomaNombre = "Francés"; }
                case 4 -> { idioma = "pt"; idiomaNombre = "Portugués"; }
                default -> {
                    System.out.println("Opción no válida.\n");
                    return;
                }
            }

            List<Libro> librosPorIdioma = libroRepository.findByIdiomasContaining(idioma);

            if (librosPorIdioma.isEmpty()) {
                System.out.println("No hay libros disponibles en " + idiomaNombre + ".\n");
            } else {
                long cantidad = libroRepository.countByLanguage(idioma);
                String palabraLibro = cantidad == 1 ? "Libro" : "Libros";
                System.out.printf("\nHay %d %s disponibles en %s:\n\n", cantidad, palabraLibro, idiomaNombre);

                librosPorIdioma.stream()
                        .sorted(Comparator.comparing(Libro::getTitulo))
                        .forEach(libro -> System.out.printf("- %s (%d descargas)\n", libro.getTitulo(), libro.getNumeroDescargas()));

                System.out.println();
            }
        } catch (InputMismatchException e) {
            teclado.nextLine();
            System.out.println("Entrada inválida. Por favor, ingrese un número válido para el idioma.\n");
        } catch (Exception e) {
            System.out.println("Error al listar libros por idioma: " + e.getMessage());
        }
    }

    private void top10LibrosMasDescargadosBaseDatosLocal() {
        try {
            var top10LibrosDescargados = libroRepository.findTop10ByOrderByNumeroDescargasDesc();

            System.out.println("\nTop 10 libros más descargados en la base de datos local:\n");

            int posicion = 1;
            for (Libro libro : top10LibrosDescargados) {
                System.out.printf("%2d. %s — %s (%d descargas) Idioma: %s\n",
                        posicion++,
                        libro.getTitulo(),
                        libro.getNombreAutor(),
                        libro.getNumeroDescargas(),
                        obtenerNombresIdiomas(libro.getIdiomas())
                );
            }

            System.out.println();
        } catch (Exception e) {
            System.out.println("Error al obtener top 10 libros: " + e.getMessage());
        }
    }

    private void ConsultarAutorPorNombre() {
        try {
            System.out.println("Ingrese el nombre del autor que desea consultar: ");
            var nombreAutor = teclado.nextLine();

            var autorExacto = autorRepository.findByNombreIgnoreCase(nombreAutor);

            if (autorExacto != null) {
                mostrarLibrosDeAutor(autorExacto);
                return;
            }

            List<Autor> autoresParecidos = autorRepository.findByNombreContainingIgnoreCase(nombreAutor);

            if (!autoresParecidos.isEmpty()) {
                System.out.println("\nNo se encontró al autor \"" + nombreAutor + "\", pero se encontraron autores similares:");
                autoresParecidos.forEach(autor ->
                        System.out.println(" - " + autor.getNombre() +
                                " (" + autor.getFechaNacimiento() + "-" + autor.getFechaMuerte() + ")")
                );
                System.out.println();
            } else {
                System.out.println("\nNo se encontró al autor \"" + nombreAutor + "\"\n");
            }
        } catch (Exception e) {
            System.out.println("Error al consultar autor por nombre: " + e.getMessage());
        }
    }

    private void mostrarLibrosDeAutor(Autor autor) {
        try {
            var librosDelAutor = libroRepository.findByAutor(autor);

            String fechas = "";
            if (autor.getFechaNacimiento() != null || autor.getFechaMuerte() != null) {
                fechas = " (" + (autor.getFechaNacimiento() != null ? autor.getFechaNacimiento() : "desconocido")
                        + "-" + (autor.getFechaMuerte() != null ? autor.getFechaMuerte() : "desconocido") + ")";
            }

            System.out.println("\nAutor: " + autor.getNombre() + fechas);

            if (librosDelAutor.size() == 1) {
                System.out.println("Libro escrito:");
            } else {
                System.out.println("Libros escritos:");
            }

            librosDelAutor.stream()
                    .sorted(Comparator.comparing(Libro::getNumeroDescargas).reversed())
                    .forEach(libro -> System.out.println(
                            "- " + libro.getTitulo() + " (" + libro.getNumeroDescargas() + " descargas)"
                    ));

            System.out.println();
        } catch (Exception e) {
            System.out.println("Error al mostrar libros de autor: " + e.getMessage());
        }
    }
}
