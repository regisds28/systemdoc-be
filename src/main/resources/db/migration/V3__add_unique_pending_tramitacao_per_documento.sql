create unique index uk_tramitacoes_documento_pendente
    on tramitacoes (documento_id)
    where status_recebimento = 'PENDENTE_RECEBIMENTO';
