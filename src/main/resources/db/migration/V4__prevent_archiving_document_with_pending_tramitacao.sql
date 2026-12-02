create or replace function validar_arquivamento_documento_sem_tramitacao_pendente()
returns trigger
language plpgsql
as
$$
begin
    if new.status = 'ARQUIVADO'
        and (tg_op = 'INSERT' or old.status is distinct from new.status)
        and exists (
            select 1
            from tramitacoes t
            where t.documento_id = new.id
              and t.status_recebimento = 'PENDENTE_RECEBIMENTO'
        ) then
        raise exception 'Documento com tramitação pendente não pode ser arquivado'
            using errcode = '23514';
    end if;

    return new;
end;
$$;

create trigger trg_validar_arquivamento_documento
    before insert or update on documentos
    for each row
execute function validar_arquivamento_documento_sem_tramitacao_pendente();
