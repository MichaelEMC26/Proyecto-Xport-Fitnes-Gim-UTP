package com.registro.controller;

import com.registro.dao.NegocioDAO;
import com.registro.dto.InformeCajaDTO;
import com.registro.dto.NegocioDTO;
import com.registro.dto.UsuarioDTO;
import com.registro.facade.InformeCajaFACADE;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Informe de Caja e Ingresos Diario (Administración > Reportes e Informes).
 * Usa el diseño de "Plantilla Informe/informe-gym.html" con los datos reales del día elegido.
 *
 * Cálculos:
 *  - Vendido del día = membresías + productos (Detalle_Ventas de los comprobantes no anulados).
 *  - Cuentas por cobrar del día = saldo que quedó pendiente de las ventas al crédito de ese día.
 *  - Cobranzas = pagos recibidos ese día de deudas de días anteriores.
 *  - Total ingresos del día (recaudado) = vendido - cuentas por cobrar + cobranzas.
 *  - Efectividad de cobro = (vendido - cuentas por cobrar) / vendido.
 */
@Named("informeCajaBean")
@ViewScoped
public class InformeCajaBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final Locale PE = Locale.forLanguageTag("es-PE");
    private static final DateTimeFormatter FECHA_LARGA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", PE);
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private transient InformeCajaFACADE facade;

    private LocalDate fecha = LocalDate.now();
    private LocalDateTime generado;
    private String generadoPor = "";
    private String sede = "Xport Fitness Gym";

    private List<InformeCajaDTO.Grupo> grupos = Collections.emptyList();
    private List<InformeCajaDTO.Comprobante> comprobantes = Collections.emptyList();
    private List<InformeCajaDTO.Turno> turnos = Collections.emptyList();
    private List<InformeCajaDTO.FormaPago> formasPago = Collections.emptyList();
    private List<Fila> movimientos = Collections.emptyList();

    private double membresias, productos, cuentasPorCobrar, cobranzas, gastos;
    private int ventasCredito, pagosCobranza, comprobantesValidos;
    private boolean consultado;

    /** Fila de "Desglose de movimientos del día". */
    public static class Fila implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String codigo, concepto, categoria, estado;
        private final double monto;

        Fila(int n, String concepto, String categoria, double monto, String estado) {
            this.codigo = String.format("%02d", n);
            this.concepto = concepto;
            this.categoria = categoria;
            this.monto = monto;
            this.estado = estado;
        }

        public String getCodigo() { return codigo; }
        public String getConcepto() { return concepto; }
        public String getCategoria() { return categoria; }
        public double getMonto() { return monto; }
        public String getEstado() { return estado; }
        public boolean isPendiente() { return "PENDIENTE".equals(estado); }
    }

    private InformeCajaFACADE facade() {
        if (facade == null) facade = new InformeCajaFACADE();
        return facade;
    }

    @PostConstruct
    public void init() {
        UsuarioDTO u = MembresiaBean.usuarioEnSesion();
        if (u != null) generadoPor = CajaBean.nombreCompleto(u);
        try {
            String cod = MembresiaBean.codEmpSesion();
            for (NegocioDTO n : new NegocioDAO().listarNegocio()) {
                if (n.getCodigo_Emp() != null && n.getCodigo_Emp().trim().equals(cod)) {
                    String nombre = n.getRazonComercial() != null && !n.getRazonComercial().isBlank()
                            ? n.getRazonComercial() : n.getRazonSocial();
                    if (nombre != null && !nombre.isBlank()) sede = nombre.trim();
                    break;
                }
            }
        } catch (RuntimeException ex) {
            // el nombre de la sede es informativo
        }
        consultar();
    }

    /** Botón Consultar (o al abrir la página: hoy). */
    public void consultar() {
        if (fecha == null) fecha = LocalDate.now();
        if (fecha.isAfter(LocalDate.now())) {
            CajaBean.mensaje(FacesMessage.SEVERITY_WARN, "La fecha no puede ser posterior a hoy.");
            fecha = LocalDate.now();
        }
        String codEmp = MembresiaBean.codEmpSesion();
        try {
            grupos = facade().VentasAgrupadasF(codEmp, fecha);
            comprobantes = facade().ComprobantesF(codEmp, fecha);
            turnos = facade().TurnosF(codEmp, fecha);
            formasPago = facade().FormasPagoF(codEmp, fecha);
            double[] cob = facade().CobrosDeudasAnterioresF(codEmp, fecha);
            cobranzas = cob[0];
            pagosCobranza = (int) cob[1];
        } catch (RuntimeException ex) {
            CajaBean.mensaje(FacesMessage.SEVERITY_ERROR, ex.getMessage());
            grupos = Collections.emptyList();
            comprobantes = Collections.emptyList();
            turnos = Collections.emptyList();
            formasPago = Collections.emptyList();
            cobranzas = 0;
            pagosCobranza = 0;
        }
        calcular();
        generado = LocalDateTime.now();
        consultado = true;
    }

    private void calcular() {
        membresias = productos = cuentasPorCobrar = gastos = 0;
        ventasCredito = comprobantesValidos = 0;
        for (InformeCajaDTO.Grupo g : grupos) {
            if (g.isMembresia()) membresias += g.getMonto(); else productos += g.getMonto();
        }
        for (InformeCajaDTO.Comprobante c : comprobantes) {
            if (c.isAnulado()) continue;
            comprobantesValidos++;
            if (c.isPendiente()) {
                cuentasPorCobrar += c.getSaldo();
                ventasCredito++;
            }
        }
        for (InformeCajaDTO.Turno t : turnos) gastos += t.getGastos();

        List<Fila> filas = new ArrayList<>();
        int n = 1;
        for (InformeCajaDTO.Grupo g : grupos) {
            if (g.isMembresia()) {
                filas.add(new Fila(n++, g.getNombre() + " (" + cantidad(g.getCantidad()) + ")", "Membresías", g.getMonto(), "PAGADO"));
            }
        }
        for (InformeCajaDTO.Grupo g : grupos) {
            if (!g.isMembresia()) {
                filas.add(new Fila(n++, "VENTA DE PRODUCTOS: " + g.getNombre() + " (" + cantidad(g.getCantidad()) + " und.)",
                        "Ventas", g.getMonto(), "PAGADO"));
            }
        }
        if (cobranzas > 0) {
            filas.add(new Fila(n++, "COBRANZA DE DEUDAS ANTERIORES (" + pagosCobranza + (pagosCobranza == 1 ? " PAGO)" : " PAGOS)"),
                    "Cobranzas", cobranzas, "PAGADO"));
        }
        if (cuentasPorCobrar > 0) {
            filas.add(new Fila(n, "MENOS: SALDO PENDIENTE DE VENTAS AL CRÉDITO (" + ventasCredito
                    + (ventasCredito == 1 ? " VENTA)" : " VENTAS)"), "Cuentas x Cobrar", -cuentasPorCobrar, "PENDIENTE"));
        }
        movimientos = filas;
    }

    private static String cantidad(double c) {
        return c == Math.rint(c) ? String.valueOf((long) c) : String.format(Locale.US, "%.2f", c);
    }

    private static String soles(double v) {
        return "S/ " + String.format(Locale.US, "%,.2f", v);
    }

    // ---------------------------------------------------------
    // Valores calculados para la página
    // ---------------------------------------------------------

    public double getVendido() { return membresias + productos; }
    public double getTotalIngresos() { return getVendido() - cuentasPorCobrar + cobranzas; }
    public double getIngresoNeto() { return getTotalIngresos() - gastos; }

    /** Cobrado / vendido, en %. */
    public double getEfectividad() {
        double v = getVendido();
        return v <= 0 ? 0 : Math.max(0, Math.min(100, (v - cuentasPorCobrar) * 100 / v));
    }

    public double getPorcMembresias() { return getVendido() <= 0 ? 0 : membresias * 100 / getVendido(); }
    public double getPorcProductos() { return getVendido() <= 0 ? 0 : productos * 100 / getVendido(); }

    public String getTendencia() {
        double e = getEfectividad();
        if (getVendido() <= 0) return "Sin ventas";
        return e >= 90 ? "Óptimo" : e >= 70 ? "Aceptable" : "Bajo";
    }

    /** SIN APERTURA / ABIERTA / CERRADA */
    public String getEstadoCaja() {
        if (turnos.isEmpty()) return "SIN APERTURA";
        for (InformeCajaDTO.Turno t : turnos) if (t.isAbierta()) return "ABIERTA";
        return "CERRADA";
    }

    public String getEstadoCajaDetalle() {
        switch (getEstadoCaja()) {
            case "SIN APERTURA": return "SIN APERTURA DE CAJA";
            case "ABIERTA": return "CAJA ABIERTA (TURNO EN CURSO)";
            default: return "CERRADA (" + turnos.size() + (turnos.size() == 1 ? " TURNO)" : " TURNOS)");
        }
    }

    public String getFormaPagoPredominante() {
        if (formasPago.isEmpty()) return "Sin pagos registrados";
        double total = 0;
        for (InformeCajaDTO.FormaPago f : formasPago) total += f.getMonto();
        InformeCajaDTO.FormaPago p = formasPago.get(0);
        String txt = p.getNombre() + (total > 0 ? String.format(Locale.US, " (%.1f%%)", p.getMonto() * 100 / total) : "");
        if (formasPago.size() > 1) txt += " y " + formasPago.get(1).getNombre();
        return txt;
    }

    public String getCodigoInforme() { return "INF-" + fecha.format(DateTimeFormatter.BASIC_ISO_DATE); }
    public String getFechaLarga() { return fecha.format(FECHA_LARGA); }
    public String getFechaCorta() { return fecha.format(FECHA_CORTA); }
    public String getGeneradoTexto() {
        return generado == null ? "" : generado.format(DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a", Locale.US));
    }

    /** Observaciones y conclusiones generadas con los datos del día. */
    public List<String> getObservaciones() {
        List<String> obs = new ArrayList<>();
        if (getVendido() <= 0 && cobranzas <= 0) {
            obs.add("No se registraron ventas ni cobranzas el " + getFechaCorta() + ".");
        } else {
            obs.add("Se emitieron " + comprobantesValidos + (comprobantesValidos == 1 ? " comprobante" : " comprobantes")
                    + " por " + soles(getVendido()) + " (membresías " + soles(membresias) + ", productos " + soles(productos)
                    + "). La recaudación del día fue de " + soles(getTotalIngresos())
                    + String.format(Locale.US, ", con una efectividad de cobro del %.1f%%.", getEfectividad()));
        }
        if (cuentasPorCobrar > 0) {
            obs.add("Quedaron " + soles(cuentasPorCobrar) + " pendientes de cobro en " + ventasCredito
                    + (ventasCredito == 1 ? " venta al crédito." : " ventas al crédito."));
        }
        if (cobranzas > 0) {
            obs.add("Se cobraron " + soles(cobranzas) + " de deudas de días anteriores.");
        }
        if (gastos > 0) {
            obs.add("Los gastos del día suman " + soles(gastos) + "; el ingreso neto es de " + soles(getIngresoNeto()) + ".");
        }
        long anulados = comprobantes.stream().filter(InformeCajaDTO.Comprobante::isAnulado).count();
        if (anulados > 0) {
            obs.add(anulados + (anulados == 1 ? " comprobante anulado no se considera" : " comprobantes anulados no se consideran")
                    + " en los totales.");
        }
        if ("ABIERTA".equals(getEstadoCaja())) {
            obs.add("La caja sigue abierta: los montos pueden cambiar hasta el cierre del turno.");
        } else if ("SIN APERTURA".equals(getEstadoCaja()) && getVendido() > 0) {
            obs.add("Hay ventas registradas, pero no hay apertura de caja para esta fecha.");
        }
        return obs;
    }

    // ---------------------------------------------------------
    // Getters / setters
    // ---------------------------------------------------------

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getHoy() { return LocalDate.now().toString(); }
    public String getGeneradoPor() { return generadoPor; }
    public String getSede() { return sede; }
    public boolean isConsultado() { return consultado; }

    public List<InformeCajaDTO.Comprobante> getComprobantes() { return comprobantes; }
    public List<InformeCajaDTO.Turno> getTurnos() { return turnos; }
    public List<InformeCajaDTO.FormaPago> getFormasPago() { return formasPago; }
    public List<Fila> getMovimientos() { return movimientos; }

    public double getMembresias() { return membresias; }
    public double getProductos() { return productos; }
    public double getCuentasPorCobrar() { return cuentasPorCobrar; }
    public double getCobranzas() { return cobranzas; }
    public double getGastos() { return gastos; }

    public String nombreTurno(String turno) { return CierreCajaBean.nombreTurno(turno) + " turno"; }
}
