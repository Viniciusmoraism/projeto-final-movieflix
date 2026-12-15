package com.ada.movieflix.etl;

public class MovieflixEtlRunner {

    public static void main(String[] args) {
        MovieflixEtlService service = new MovieflixEtlService();
        EtlReport report = service.run();

        System.out.println("ETL finalizado");
        System.out.println("Filmes lidos: " + report.moviesRead());
        System.out.println("Usuarios lidos: " + report.usersRead());
        System.out.println("Avaliacoes lidas: " + report.ratingsRead());
        System.out.println("Filmes carregados: " + report.moviesLoaded());
        System.out.println("Usuarios carregados: " + report.usersLoaded());
        System.out.println("Avaliacoes carregadas: " + report.ratingsLoaded());
        System.out.println("Registros invalidos ignorados: " + report.invalidRecords());

        if (!report.warnings().isEmpty()) {
            System.out.println("Avisos de validacao:");
            report.warnings().forEach(System.out::println);
        }
    }
}
