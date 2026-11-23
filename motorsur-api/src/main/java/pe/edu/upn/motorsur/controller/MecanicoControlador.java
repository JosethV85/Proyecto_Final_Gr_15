package pe.edu.upn.motorsur.controller;

import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upn.motorsur.dto.MecanicoResponse;
import pe.edu.upn.motorsur.seguridad.SesionFalsa;
import pe.edu.upn.motorsur.service.MecanicoServicio;

@RestController
@RequestMapping("/api/mecanicos")
@CrossOrigin(origins = "http://localhost:4200")
public class MecanicoControlador {

    private final MecanicoServicio mecanicoServicio;
    private final SesionFalsa sesion;

    public MecanicoControlador(MecanicoServicio mecanicoServicio, SesionFalsa sesion) {
        this.mecanicoServicio = mecanicoServicio;
        this.sesion = sesion;
    }

    @GetMapping
    public List<MecanicoResponse> listarActivos(
            @RequestHeader(name = "Authorization", required = false) String autorizacion) {
        sesion.exigir(autorizacion);
        return mecanicoServicio.listarActivos();
    }
}
