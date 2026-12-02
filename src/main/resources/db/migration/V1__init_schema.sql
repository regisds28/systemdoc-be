create table documentos (
    id uuid not null,
    protocolo varchar(255) not null,
    titulo varchar(255) not null,
    tipo varchar(255) not null,
    conteudo varchar(4000) not null,
    status varchar(255) not null,
    unidade_atual_id uuid not null,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null
);

create table tramitacoes (
    id uuid not null,
    documento_id uuid not null,
    unidade_origem_id uuid not null,
    unidade_destino_id uuid not null,
    despachante varchar(255) not null,
    despacho varchar(2000) not null,
    status_recebimento varchar(50) not null,
    tramitado_em timestamp with time zone not null,
    recebido_em timestamp with time zone,
    recusado_em timestamp with time zone,
    justificativa_recusa varchar(2000)
);

create table assinaturas (
    id uuid not null,
    documento_id uuid not null,
    assinado_em timestamp with time zone not null
);

create table unidades_tramitadoras (
    id uuid not null,
    sigla varchar(255) not null,
    nome varchar(255) not null,
    ativa boolean not null,
    criada_em timestamp with time zone not null
);

create table event_publication (
    id uuid not null,
    publication_date timestamp with time zone not null,
    listener_id varchar(255) not null,
    serialized_event text not null,
    event_type varchar(1024) not null,
    completion_date timestamp with time zone,
    last_resubmission_date timestamp with time zone,
    completion_attempts integer not null,
    status varchar(255) not null
);

create table event_publication_archive (
    id uuid not null,
    publication_date timestamp with time zone not null,
    listener_id varchar(255) not null,
    serialized_event text not null,
    event_type varchar(1024) not null,
    completion_date timestamp with time zone,
    last_resubmission_date timestamp with time zone,
    completion_attempts integer not null,
    status varchar(255) not null
);

alter table documentos
    add constraint pk_documentos primary key (id);

alter table tramitacoes
    add constraint pk_tramitacoes primary key (id);

alter table assinaturas
    add constraint pk_assinaturas primary key (id);

alter table unidades_tramitadoras
    add constraint pk_unidades_tramitadoras primary key (id);

alter table event_publication
    add constraint pk_event_publication primary key (id);

alter table event_publication_archive
    add constraint pk_event_publication_archive primary key (id);

alter table documentos
    add constraint uk_documentos_protocolo unique (protocolo);

alter table unidades_tramitadoras
    add constraint uk_unidades_tramitadoras_sigla unique (sigla);

alter table documentos
    add constraint fk_documentos_unidade_atual
    foreign key (unidade_atual_id) references unidades_tramitadoras (id);

alter table tramitacoes
    add constraint fk_tramitacoes_unidade_origem
    foreign key (unidade_origem_id) references unidades_tramitadoras (id);

alter table tramitacoes
    add constraint fk_tramitacoes_unidade_destino
    foreign key (unidade_destino_id) references unidades_tramitadoras (id);

alter table assinaturas
    add constraint fk_assinaturas_documento
    foreign key (documento_id) references documentos (id);

create index idx_documentos_unidade_atual on documentos (unidade_atual_id);
create index idx_tramitacoes_documento_id on tramitacoes (documento_id);
create index idx_tramitacoes_unidade_origem_id on tramitacoes (unidade_origem_id);
create index idx_tramitacoes_unidade_destino_id on tramitacoes (unidade_destino_id);
create index idx_tramitacoes_status_recebimento on tramitacoes (status_recebimento);
create index idx_event_publication_status on event_publication (status);
create index idx_event_publication_completion_date on event_publication (completion_date);
create index idx_event_publication_archive_status on event_publication_archive (status);

comment on table documentos is 'Documentos protocolados e seu ciclo de vida.';
comment on column documentos.id is 'Identificador unico do documento.';
comment on column documentos.protocolo is 'Numero de protocolo do documento.';
comment on column documentos.titulo is 'Titulo do documento.';
comment on column documentos.tipo is 'Tipo de documento (ex.: OFICIO).';
comment on column documentos.conteudo is 'Conteudo textual do documento.';
comment on column documentos.status is 'Status atual do documento.';
comment on column documentos.unidade_atual_id is 'Unidade tramitadora atual do documento.';
comment on column documentos.criado_em is 'Data/hora de criacao do registro.';
comment on column documentos.atualizado_em is 'Data/hora da ultima atualizacao do registro.';

comment on table tramitacoes is 'Movimentacoes registradas entre unidades.';
comment on column tramitacoes.id is 'Identificador unico da tramitacao.';
comment on column tramitacoes.documento_id is 'Documento relacionado a tramitacao.';
comment on column tramitacoes.unidade_origem_id is 'Unidade de origem da tramitacao.';
comment on column tramitacoes.unidade_destino_id is 'Unidade de destino da tramitacao.';
comment on column tramitacoes.despachante is 'Responsavel pelo despacho.';
comment on column tramitacoes.despacho is 'Texto do despacho.';
comment on column tramitacoes.status_recebimento is 'Status do recebimento da tramitacao.';
comment on column tramitacoes.tramitado_em is 'Data/hora da tramitacao.';
comment on column tramitacoes.recebido_em is 'Data/hora do recebimento da tramitacao.';
comment on column tramitacoes.recusado_em is 'Data/hora da recusa da tramitacao.';
comment on column tramitacoes.justificativa_recusa is 'Justificativa informada na recusa.';

comment on table assinaturas is 'Assinaturas concluidas de documentos.';
comment on column assinaturas.id is 'Identificador unico da assinatura.';
comment on column assinaturas.documento_id is 'Documento assinado.';
comment on column assinaturas.assinado_em is 'Data/hora em que a assinatura foi concluida.';

comment on table unidades_tramitadoras is 'Cadastro de unidades tramitadoras.';
comment on column unidades_tramitadoras.id is 'Identificador unico da unidade tramitadora.';
comment on column unidades_tramitadoras.sigla is 'Sigla da unidade.';
comment on column unidades_tramitadoras.nome is 'Nome da unidade tramitadora.';
comment on column unidades_tramitadoras.ativa is 'Indica se a unidade esta ativa.';
comment on column unidades_tramitadoras.criada_em is 'Data/hora de criacao da unidade.';

comment on table event_publication is 'Fila de publicacao de eventos do Spring Modulith.';
comment on column event_publication.id is 'Identificador da publicacao de evento.';
comment on column event_publication.publication_date is 'Data/hora da publicacao do evento.';
comment on column event_publication.listener_id is 'Identificador do listener destinatario.';
comment on column event_publication.serialized_event is 'Payload serializado do evento.';
comment on column event_publication.event_type is 'Tipo Java do evento publicado.';
comment on column event_publication.completion_date is 'Data/hora de conclusao do processamento.';
comment on column event_publication.last_resubmission_date is 'Data/hora da ultima re-submissao.';
comment on column event_publication.completion_attempts is 'Quantidade de tentativas de conclusao.';
comment on column event_publication.status is 'Status da publicacao de evento.';

comment on table event_publication_archive is 'Historico arquivado de publicacao de eventos do Spring Modulith.';
comment on column event_publication_archive.id is 'Identificador do evento arquivado.';
comment on column event_publication_archive.publication_date is 'Data/hora da publicacao original.';
comment on column event_publication_archive.listener_id is 'Identificador do listener destinatario.';
comment on column event_publication_archive.serialized_event is 'Payload serializado do evento.';
comment on column event_publication_archive.event_type is 'Tipo Java do evento publicado.';
comment on column event_publication_archive.completion_date is 'Data/hora de conclusao do processamento.';
comment on column event_publication_archive.last_resubmission_date is 'Data/hora da ultima re-submissao.';
comment on column event_publication_archive.completion_attempts is 'Quantidade de tentativas de conclusao.';
comment on column event_publication_archive.status is 'Status da publicacao de evento arquivada.';
