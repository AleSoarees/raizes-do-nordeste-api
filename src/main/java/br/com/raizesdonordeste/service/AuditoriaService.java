package br.com.raizesdonordeste.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.raizesdonordeste.model.AcaoAuditoria;
import br.com.raizesdonordeste.model.Auditoria;
import br.com.raizesdonordeste.model.EntidadeAuditoria;
import br.com.raizesdonordeste.repository.AuditoriaRepository;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional
    public void registrar(Long usuarioId, AcaoAuditoria acao, EntidadeAuditoria entidade,
            Long entidadeId, String detalhes) {
        auditoriaRepository.save(new Auditoria(usuarioId, acao, entidade, entidadeId, detalhes));
    }
}