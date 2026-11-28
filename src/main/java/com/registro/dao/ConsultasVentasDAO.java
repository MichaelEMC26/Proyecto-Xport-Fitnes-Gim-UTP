/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.registro.dao;

import com.registro.config.ConexionBD;
import com.registro.dto.ConsultasVentasDTO;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author Ing
 */
public class ConsultasVentasDAO {
    
    public List<ConsultasVentasDTO> Consulta_VentasXDias(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_VentasXDias(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                Date sqlFecha = rs.getDate("Fecha");
                Time sqlHora = rs.getTime("Hora");
                
                item.setFecha(rs.getDate("Fecha")!= null ? sqlFecha.toLocalDate(): null);
                item.setHora(rs.getTime("Hora")!= null ? sqlHora.toLocalTime(): null);
                
                item.setPedido(rs.getString("Pedido"));
                item.setDocumento(rs.getString("Documento"));
                item.setComprobante(rs.getString("Comprobante"));
                item.setCliente(rs.getString("Cliente"));
                item.setCondicion(rs.getString("Condicion"));
                item.setFormaPago(rs.getString("FormaPago"));
                item.setTurno(rs.getString("Turno"));
                item.setVendedor(rs.getString("Vendedor"));
                item.setSubTotal(rs.getDouble("SubTotal"));
                item.setIGV(rs.getDouble("IGV"));
                item.setTotal(rs.getDouble("Total"));
                item.setEstado(rs.getString("Estado"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    
    public List<ConsultasVentasDTO> Consulta_VentasXCajero(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_VentasXVendedor(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                Date sqlFecha = rs.getDate("Fecha");
                Time sqlHora = rs.getTime("Hora");
                
                item.setFecha(rs.getDate("Fecha")!= null ? sqlFecha.toLocalDate(): null);
                item.setHora(rs.getTime("Hora")!= null ? sqlHora.toLocalTime(): null);
                
                item.setPedido(rs.getString("Pedido"));
                item.setDocumento(rs.getString("Documento"));
                item.setComprobante(rs.getString("Comprobante"));
                item.setCliente(rs.getString("Cliente"));
                item.setCondicion(rs.getString("Condicion"));
                item.setFormaPago(rs.getString("FormaPago"));
                item.setTurno(rs.getString("Turno"));
                item.setTotal(rs.getDouble("Total"));
                item.setEstado(rs.getString("Estado"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    
    public List<ConsultasVentasDTO> Consulta_TurnosXDias(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_TurnosXDias(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                item.setPedido(rs.getString("Nro"));
                
                Date sqlFecha = rs.getDate("FechaTurno"); 
                item.setFecha(rs.getDate("FechaTurno")!= null ? sqlFecha.toLocalDate(): null);

                item.setTurno(rs.getString("Turno"));
                item.setApertura(rs.getString("Apertura"));
                item.setCierre(rs.getString("Cierre"));
                item.setResponsable(rs.getString("Responsable"));
                item.setMontoInicial(rs.getDouble("MontoInicial"));
                item.setVentaDia(rs.getDouble("VentaDia"));
                item.setContado(rs.getString("Contado"));
                item.setCredito(rs.getString("Credito"));
                item.setEfectivo(rs.getDouble("Efectivo"));
                item.setDeposito(rs.getDouble("Deposito"));
                item.setCobros(rs.getDouble("Cobros"));
                item.setGastos(rs.getDouble("Gastos"));
                item.setEfectivoActual(rs.getDouble("EfectivoActual"));
                item.setEstado(rs.getString("Estado"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    public List<ConsultasVentasDTO> Consulta_HistorialMembresias(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_HistorialMembresias(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                item.setRegistro(rs.getString("Registro"));
                item.setPedido(rs.getString("Pedido"));
                item.setDocumento(rs.getString("Documento"));
                item.setCliente(rs.getString("Cliente"));
                item.setMembresia(rs.getString("Membresia"));
                
                Date sqlFechaInicio = rs.getDate("FechaInicio"); 
                item.setFechaInicio(rs.getDate("FechaInicio")!= null ? sqlFechaInicio.toLocalDate(): null);
                
                Date sqlFechaFin = rs.getDate("FechaFin");
                item.setFechaFin(rs.getDate("FechaFin")!= null ? sqlFechaFin.toLocalDate(): null);
               
                item.setResponsable(rs.getString("Responsable"));
                item.setMontoInicial(rs.getDouble("MontoInicial"));
                item.setVentaDia(rs.getDouble("VentaDia"));
                item.setContado(rs.getString("Contado"));
                item.setCredito(rs.getString("Credito"));
                item.setEfectivo(rs.getDouble("Efectivo"));
                item.setDeposito(rs.getDouble("Deposito"));
                item.setCobros(rs.getDouble("Cobros"));
                item.setGastos(rs.getDouble("Gastos"));
                item.setEfectivoActual(rs.getDouble("EfectivoActual"));
                item.setEstado(rs.getString("Estado"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    
    public List<ConsultasVentasDTO> Consulta_HistorialAsistencias(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_HistorialAsistencias(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                Date sqlFecha = rs.getDate("Fecha"); 
                item.setFecha(rs.getDate("Fecha")!= null ? sqlFecha.toLocalDate(): null);
                
                Time sqlHora = rs.getTime("Hora");
                item.setHora(rs.getTime("Hora")!= null ? sqlHora.toLocalTime(): null);
                
                item.setRegistro(rs.getString("Asistencia"));
                item.setPedido(rs.getString("Documento"));
                item.setDocumento(rs.getString("Cliente"));
                item.setCliente(rs.getString("Membresia"));
                item.setMembresia(rs.getString("Registro"));
                
                Date sqlFechaIni = rs.getDate("FechaInicio");
                item.setFechaInicio(rs.getDate("FechaInicio")!= null ? sqlFechaIni.toLocalDate(): null);
               
                Date sqlFechaFin = rs.getDate("FechaFin");
                item.setFechaFin(rs.getDate("FechaFin")!= null ? sqlFechaFin.toLocalDate(): null);
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    
    public List<ConsultasVentasDTO> Consulta_HistorialVentaProductos(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_HistorialVentaProductos(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                Date sqlFecha = rs.getDate("Fecha"); 
                item.setFecha(rs.getDate("Fecha")!= null ? sqlFecha.toLocalDate(): null);

                item.setComprobante(rs.getString("Comprobante"));
                item.setCliente(rs.getString("Cliente"));
                item.setCodigo(rs.getString("Codigo"));
                item.setProducto(rs.getString("Producto"));
                item.setCantidad(rs.getDouble("Cantidad"));
                item.setPrecio(rs.getDouble("Precio"));
                item.setImporte(rs.getDouble("Importe"));
                item.setEstado(rs.getString("Estado"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    
    public List<ConsultasVentasDTO> Consulta_HistorialComprasMercaderia(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_HistorialComprasMercaderia(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                Date sqlFecha = rs.getDate("Fecha"); 
                item.setFecha(rs.getDate("Fecha")!= null ? sqlFecha.toLocalDate(): null);

                item.setRegistro(rs.getString("Registro"));
                item.setProveedor(rs.getString("Proveedor"));
                item.setDocumento(rs.getString("Documento"));
                item.setCodigo(rs.getString("Codigo"));
                item.setProducto(rs.getString("Producto"));
                item.setCantidad(rs.getDouble("Cantidad"));
                item.setPrecioCosto(rs.getDouble("PrecioCosto"));
                item.setImporte(rs.getDouble("Importe"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    public List<ConsultasVentasDTO> Consulta_HistorialCobranzasClientes(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_HistorialCobranzasClientes(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                Date sqlFecha = rs.getDate("Fecha"); 
                item.setFecha(rs.getDate("Fecha")!= null ? sqlFecha.toLocalDate(): null);

                item.setCuenta(rs.getString("Cuenta"));
                item.setPago(rs.getString("Pago"));
                item.setDocumento(rs.getString("Documento"));
                item.setCliente(rs.getString("Cliente"));
                item.setVenta(rs.getDouble("Venta"));
                item.setDeuda(rs.getDouble("Deuda"));
                item.setCobrado(rs.getDouble("Cobrado"));
                item.setSaldo(rs.getDouble("Saldo"));
                item.setCobrado(rs.getDouble("Cobrado"));
                item.setUsuario(rs.getString("Usuario"));
                item.setEstado(rs.getString("Estado"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    
    public List<ConsultasVentasDTO> Consulta_HistorialPagosProveedores(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_HistorialPagosProveedores(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                Date sqlFecha = rs.getDate("Fecha"); 
                item.setFecha(rs.getDate("Fecha")!= null ? sqlFecha.toLocalDate(): null);

                item.setCuenta(rs.getString("Cuenta"));
                item.setPago(rs.getString("Pago"));
                item.setRuc(rs.getString("Ruc"));
                item.setProveedor(rs.getString("Proveedor"));
                item.setDocumento(rs.getString("Documento"));
                item.setDeuda(rs.getDouble("Deuda"));
                item.setPagado(rs.getDouble("Pagado"));
                item.setSaldo(rs.getDouble("Saldo"));
                item.setUsuario(rs.getString("Usuario"));
                item.setEstado(rs.getString("Estado"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
    
    public List<ConsultasVentasDTO> Consulta_HistorialGastosDiversos(String CodEmp, LocalDate Desde, LocalDate Hasta, String Filtro)
    {
        List<ConsultasVentasDTO> lista = new ArrayList<>();
        
        Connection cn = null;
        CallableStatement cs = null;
        ResultSet rs = null;
        
        try
        {
            cn = ConexionBD.obtenerConexion();
            String sql = "{call sp_Consulta_HistorialGastosDiversos(?,?,?,?)}";
            cs = cn.prepareCall(sql);
            cs.setString(1,CodEmp);
            cs.setDate(2,Desde != null ? Date.valueOf(Desde) : null);
            cs.setDate(3,Hasta != null ? Date.valueOf(Hasta) : null);
            cs.setString(4,Filtro);
            
            rs= cs.executeQuery();
            
            while(rs.next())
            {   
                ConsultasVentasDTO item = new ConsultasVentasDTO();
                
                Date sqlFecha = rs.getDate("Fecha"); 
                item.setFecha(rs.getDate("Fecha")!= null ? sqlFecha.toLocalDate(): null);

                item.setCodigo(rs.getString("Codigo"));
                item.setConcepto(rs.getString("Concepto"));
                item.setReferencia(rs.getString("Referencia"));
                item.setDocumento(rs.getString("Documento"));
                item.setDetalle(rs.getString("Detalle"));
                item.setImporte(rs.getDouble("Importe"));
                item.setUsuario(rs.getString("Usuario"));
                
                lista.add(item);
            }
        }
        catch(SQLException ex)
        {
            throw new IllegalStateException("No se puede mostrar la Informacion" + ex.getMessage(), ex);
        }
        
        return lista;
    }
}
