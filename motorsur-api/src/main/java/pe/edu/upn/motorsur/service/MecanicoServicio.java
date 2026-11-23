package pe.edu.upn.motorsur.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upn.motorsur.dto.MecanicoResponse;
import pe.edu.upn.motorsur.mapper.Mapeador;
import pe.edu.upn.motorsur.repository.MecanicoRepositorio;

@Service
public class MecanicoServicio {

    private final MecanicoRepositorio mecanicoRepositorio;

    public MecanicoServicio(MecanicoRepositorio mecanicoRepositorio) {
        this.mecanicoRepositorio = mecanicoRepositorio;
    }

    @Transactional(readOnly = true)
    public List<MecanicoResponse> listarActivos() {
        return mecanicoRepositorio.findByActivoTrueOrderByNombresAsc().stream()
                .map(Mapeador::mecanicoADto)
                .toList();
    }
}
