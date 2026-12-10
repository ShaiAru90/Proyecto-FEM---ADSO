package com.sena.adso.service;

import com.sena.adso.model.*;
import com.sena.adso.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PrestamoService {

    @Autowired
    private PrestamoRepository prestamoRepo;
    @Autowired
    private TipoPrestamoRepository tipoRepo;
    @Autowired
    private EmpleadoRepository empleadoRepo;
    @Autowired
    private PlanPagoRepository planPagoRepo; // Ya lo tenemos inyectado

    @Transactional
    public Prestamo solicitarPrestamo(Integer idEmpleado, Integer idTipo, BigDecimal monto, Integer plazo, Boolean descuentaNomina) {

        EmpleadoModel empleado = empleadoRepo.findById(idEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado con el ID: " + idEmpleado));

        TipoPrestamo tipo = tipoRepo.findById(idTipo)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de préstamo no válido con el ID: " + idTipo));

        // Calcular la cuota mensual (Sistema Francés)
        BigDecimal tasaMensual = tipo.getTasa().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal cuota = calcularCuota(monto, tasaMensual, plazo);

        Prestamo prestamo = new Prestamo();

        // CORREGIDO AQUÍ: Usamos setIdEmpleado para no pisar el ID del préstamo
        prestamo.setIdEmpleado(empleado.getId());

        prestamo.setTipo(tipo);
        prestamo.setMonto(monto);
        prestamo.setPlazoMeses(plazo);
        prestamo.setTasa(tipo.getTasa());
        prestamo.setCuotaMensual(cuota);
        prestamo.setDescuentaNomina(descuentaNomina != null ? descuentaNomina : true);
        prestamo.setEstado("solicitado");
        prestamo.setFechaSolicitud(LocalDate.now());

        // 1. Guardamos primero el préstamo para que la BD le asigne su ID real
        Prestamo prestamoGuardado = prestamoRepo.save(prestamo);

        // 2. Generamos el plan de pagos
        List<PlanPago> plan = generarPlanPagos(prestamoGuardado, tasaMensual);

        // 3. Guardamos el plan de pagos en su propia tabla
        planPagoRepo.saveAll(plan);

        // 4. Se lo asignamos al préstamo para que salga en el JSON de respuesta
        prestamoGuardado.setPlanPagos(plan);

        return prestamoGuardado;
    }

    // --- FÓRMULA MATEMÁTICA (SISTEMA FRANCÉS) ---
    private BigDecimal calcularCuota(BigDecimal monto, BigDecimal tasa, int plazo) {
        double i = tasa.doubleValue();
        if (i == 0) {
            return monto.divide(BigDecimal.valueOf(plazo), 2, RoundingMode.HALF_UP);
        }
        double factor = i / (1 - Math.pow(1 + i, -plazo));
        return BigDecimal.valueOf(monto.doubleValue() * factor).setScale(2, RoundingMode.HALF_UP);
    }

    // --- PLAN DE PAGOS MES A MES ---
    private List<PlanPago> generarPlanPagos(Prestamo prestamo, BigDecimal tasaMensual) {
        List<PlanPago> plan = new ArrayList<>();
        double saldo = prestamo.getMonto().doubleValue();
        double i = tasaMensual.doubleValue();
        double cuota = prestamo.getCuotaMensual().doubleValue();

        for (int k = 1; k <= prestamo.getPlazoMeses(); k++) {
            double interes = saldo * i;
            double abono = cuota - interes;
            saldo -= abono;

            if (k == prestamo.getPlazoMeses()) {
                saldo = 0;
            }

            PlanPago pago = new PlanPago();
            pago.setPrestamo(prestamo);
            pago.setNumeroCuota(k);
            pago.setFechaPago(prestamo.getFechaSolicitud().plusMonths(k));
            pago.setCuota(BigDecimal.valueOf(cuota).setScale(2, RoundingMode.HALF_UP));
            pago.setInteres(BigDecimal.valueOf(interes).setScale(2, RoundingMode.HALF_UP));
            pago.setAbonoCapital(BigDecimal.valueOf(abono).setScale(2, RoundingMode.HALF_UP));
            pago.setSaldo(BigDecimal.valueOf(Math.max(saldo, 0)).setScale(2, RoundingMode.HALF_UP));
            plan.add(pago);
        }
        return plan;
    }

    public List<Prestamo> listarPrestamos() {
        return prestamoRepo.findAll();
    }
}
