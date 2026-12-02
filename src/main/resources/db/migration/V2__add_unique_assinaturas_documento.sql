alter table assinaturas
    add constraint uk_assinaturas_documento unique (documento_id);
