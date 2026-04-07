package com.proyecto.AccesoUsuarios.Utils;

import java.awt.Color;
import java.io.IOException;
import java.util.List;

import com.lowagie.text.Document; // Importante: Spring Boot 3 usa Jakarta
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.proyecto.AccesoUsuarios.model.Usuario;

import jakarta.servlet.http.HttpServletResponse;

public class UsuarioExporterPDF {

    private final List<Usuario> listaUsuarios;

    public UsuarioExporterPDF(List<Usuario> listaUsuarios) {
        this.listaUsuarios = listaUsuarios;
    }

    private void escribirCabeceraDeLaTabla(PdfPTable tabla) {
        PdfPCell celda = new PdfPCell();
        celda.setBackgroundColor(new Color(78, 115, 223)); // Azul tipo Bootstrap
        celda.setPadding(5);

        Font fuente = FontFactory.getFont(FontFactory.HELVETICA);
        fuente.setColor(Color.WHITE);

        celda.setPhrase(new Phrase("ID", fuente));
        tabla.addCell(celda);

        celda.setPhrase(new Phrase("Usuario", fuente));
        tabla.addCell(celda);

        celda.setPhrase(new Phrase("Email", fuente));
        tabla.addCell(celda);

        celda.setPhrase(new Phrase("Teléfono", fuente));
        tabla.addCell(celda);

        celda.setPhrase(new Phrase("Rol", fuente));
        tabla.addCell(celda);
        
        celda.setPhrase(new Phrase("Estado", fuente));
        tabla.addCell(celda);
    }

    private void escribirDatosDeLaTabla(PdfPTable tabla) {
        for (Usuario usuario : listaUsuarios) {
            tabla.addCell(String.valueOf(usuario.getId()));
            tabla.addCell(usuario.getUserName());
            tabla.addCell(usuario.getEmail() != null ? usuario.getEmail() : "Sin dato");
            tabla.addCell(usuario.getTelefono() != null ? usuario.getTelefono() : "Sin dato");
            tabla.addCell(usuario.getRol());
            
            // Lógica para mostrar Activo/Inactivo en lugar de true/false
            String estado = usuario.isHabilitado() ? "Activo" : "Inactivo";
            tabla.addCell(estado);
        }
    }

    public void exportar(HttpServletResponse response) throws DocumentException, IOException {
        Document documento = new Document(PageSize.A4);
        PdfWriter.getInstance(documento, response.getOutputStream());

        documento.open();

        // Título del PDF
        Font fuente = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        fuente.setSize(18);
        fuente.setColor(new Color(44, 62, 80));

        Paragraph p = new Paragraph("Reporte de Usuarios del Sistema", fuente);
        p.setAlignment(Paragraph.ALIGN_CENTER);

        documento.add(p);

        // Tabla con 6 columnas
        PdfPTable tabla = new PdfPTable(6);
        tabla.setWidthPercentage(100f);
        tabla.setWidths(new float[] {1.0f, 2.5f, 3.0f, 2.0f, 1.5f, 1.5f});
        tabla.setSpacingBefore(10);

        escribirCabeceraDeLaTabla(tabla);
        escribirDatosDeLaTabla(tabla);

        documento.add(tabla);
        documento.close();
    }
}