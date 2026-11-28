package com.registro.facade;

import com.registro.dao.CajaDAO;
import com.registro.dao.InformeCajaDAO;
import com.registro.dto.InformeCajaDTO;
import java.time.LocalDate;
import java.util.List;

/** Informe de Caja e Ingresos Diario. */
public class InformeCajaFACADE {

    private final InformeCajaDAO dao = new InformeCajaDAO();
    private final CajaDAO cajaDao = new CajaDAO();

    public List<InformeCajaDTO.Grupo> VentasAgrupadasF(String codEmp, LocalDate dia) {
        return dao.VentasAgrupadas(codEmp, dia);
    }

    public List<InformeCajaDTO.Comprobante> ComprobantesF(String codEmp, LocalDate dia) {
        return dao.Comprobantes(codEmp, dia);
    }

    public double[] CobrosDeudasAnterioresF(String codEmp, LocalDate dia) {
        return dao.CobrosDeudasAnteriores(codEmp, dia);
    }

    public List<InformeCajaDTO.FormaPago> FormasPagoF(String codEmp, LocalDate dia) {
        return dao.FormasPago(codEmp, dia);
    }

    /**
     * Turnos del día. En los turnos todavía abiertos AperturaCierreCaja aún no tiene los gastos
     * (se graban al cerrar): se consultan con sp_ListaGastosDiaXTurno, como en el cierre de caja.
     */
    public List<InformeCajaDTO.Turno> TurnosF(String codEmp, LocalDate dia) {
        List<InformeCajaDTO.Turno> turnos = dao.Turnos(codEmp, dia);
        for (InformeCajaDTO.Turno t : turnos) {
            if (t.isAbierta()) {
                t.setGastos(cajaDao.ListaGastosDiaXTurno(codEmp, dia.atStartOfDay(), t.getIdAperturaCierre()).getMonto());
            }
        }
        return turnos;
    }
}
