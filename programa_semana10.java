package com.minsalud.covid;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Main {
    private static final int TOTAL_CIUDADANOS = 500;
    private static final int VACUNADOS_PFIZER = 75;
    private static final int VACUNADOS_ASTRAZENECA = 75;

    public static void main(String[] args) {

        // 1. Generar conjuntos ficticios de datos
        Set<Ciudadano> todosCiudadanos = generarCiudadanos(TOTAL_CIUDADANOS);
        Set<Ciudadano> vacunadosPfizer = generarVacunados(todosCiudadanos, VACUNADOS_PFIZER);
        Set<Ciudadano> vacunadosAstraZeneca = generarVacunados(todosCiudadanos, VACUNADOS_ASTRAZENECA);

        // 2. Aplicar operaciones de teoría de conjuntos
        
        // Ciudadanos que no se han vacunado: Todos - (Pfizer U AstraZeneca)
        Set<Ciudadano> vacunadosTotales = new HashSet<>(vacunadosPfizer);
        vacunadosTotales.addAll(vacunadosAstraZeneca);
        Set<Ciudadano> noVacunados = new HashSet<>(todosCiudadanos);
        noVacunados.removeAll(vacunadosTotales);

        // Ciudadanos que han recibido ambas dosis: Pfizer ∩ AstraZeneca
        Set<Ciudadano> ambasDosis = new HashSet<>(vacunadosPfizer);
        ambasDosis.retainAll(vacunadosAstraZeneca);

        // Ciudadanos que solo han recibido la vacuna de Pfizer: Pfizer - AstraZeneca
        Set<Ciudadano> soloPfizer = new HashSet<>(vacunadosPfizer);
        soloPfizer.removeAll(vacunadosAstraZeneca);

        // Ciudadanos que solo han recibido la vacuna de AstraZeneca: AstraZeneca - Pfizer
        Set<Ciudadano> soloAstraZeneca = new HashSet<>(vacunadosAstraZeneca);
        soloAstraZeneca.removeAll(vacunadosPfizer);
        
        // 3. Imprimir resultados en consola
        System.out.println("--- Reporte de Vacunación COVID-19 ---");
        System.out.println("Ciudadanos que no se han vacunado: " + noVacunados.size());
        System.out.println("Ciudadanos con ambas dosis: " + ambasDosis.size());
        System.out.println("Ciudadanos solo con Pfizer: " + soloPfizer.size());
        System.out.println("Ciudadanos solo con AstraZeneca: " + soloAstraZeneca.size());

        // 4. Generar reporte PDF
        generarReportePDF(noVacunados, ambasDosis, soloPfizer, soloAstraZeneca);
        System.out.println("\nReporte PDF generado exitosamente en 'reporte_vacunacion.pdf'");
    }

    /**
     * Genera un conjunto de ciudadanos ficticios.
     * @param count El número de ciudadanos a generar.
     * @return Un Set con los ciudadanos.
     */
    private static Set<Ciudadano> generarCiudadanos(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> new Ciudadano("Ciudadano " + i))
                .collect(Collectors.toSet());
    }

    /**
     * Selecciona aleatoriamente un subconjunto de ciudadanos.
     * @param sourceSet El conjunto del cual seleccionar.
     * @param count El número de ciudadanos a seleccionar.
     * @return Un Set con el subconjunto de ciudadanos.
     */
    private static Set<Ciudadano> generarVacunados(Set<Ciudadano> sourceSet, int count) {
        Set<Ciudadano> resultSet = new HashSet<>();
        Object[] ciudadanosArray = sourceSet.toArray();
        Random rand = new Random();

        while (resultSet.size() < count) {
            int randomIndex = rand.nextInt(ciudadanosArray.length);
            resultSet.add((Ciudadano) ciudadanosArray[randomIndex]);
        }
        return resultSet;
    }

    /**
     * Genera un reporte en formato PDF con los resultados.
     */
    private static void generarReportePDF(Set<Ciudadano> noVacunados, Set<Ciudadano> ambasDosis,
                                           Set<Ciudadano> soloPfizer, Set<Ciudadano> soloAstraZeneca) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream("reporte_vacunacion.pdf"));
            document.open();
            document.addTitle("Reporte de Vacunación COVID-19");
            
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);

            // Título
            Paragraph title = new Paragraph("Reporte de Vacunación COVID-19", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(Chunk.NEWLINE);

            // Ciudadanos que no se han vacunado
            document.add(new Paragraph("Ciudadanos que no se han vacunado (" + noVacunados.size() + ")", sectionFont));
            document.add(new Paragraph(noVacunados.toString()));
            document.add(Chunk.NEWLINE);

            // Ciudadanos con ambas dosis
            document.add(new Paragraph("Ciudadanos con ambas dosis (" + ambasDosis.size() + ")", sectionFont));
            document.add(new Paragraph(ambasDosis.toString()));
            document.add(Chunk.NEWLINE);

            // Ciudadanos solo con Pfizer
            document.add(new Paragraph("Ciudadanos que solo han recibido la vacuna de Pfizer (" + soloPfizer.size() + ")", sectionFont));
            document.add(new Paragraph(soloPfizer.toString()));
            document.add(Chunk.NEWLINE);

            // Ciudadanos solo con AstraZeneca
            document.add(new Paragraph("Ciudadanos que solo han recibido la vacuna de AstraZeneca (" + soloAstraZeneca.size() + ")", sectionFont));
            document.add(new Paragraph(soloAstraZeneca.toString()));
            document.add(Chunk.NEWLINE);
            
            document.close();
            
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
        }
    }
}