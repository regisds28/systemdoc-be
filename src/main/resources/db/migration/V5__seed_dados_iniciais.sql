do
$$
begin
    if current_database() <> 'systemdoc_test' then
        insert into unidades_tramitadoras (id, sigla, nome, ativa, criada_em)
        values
            ('00000000-0000-0000-0000-000000000001', 'GAB', 'Gabinete', true, '2026-01-02T09:00:00Z'),
            ('00000000-0000-0000-0000-000000000002', 'SG', 'Secretaria Geral', true, '2026-01-02T09:05:00Z'),
            ('00000000-0000-0000-0000-000000000003', 'DTI', 'Diretoria de Tecnologia da Informacao', true, '2026-01-02T09:10:00Z'),
            ('00000000-0000-0000-0000-000000000004', 'AJ', 'Assessoria Juridica', true, '2026-01-02T09:15:00Z'),
            ('00000000-0000-0000-0000-000000000005', 'ARQ', 'Arquivo Central', true, '2026-01-02T09:20:00Z');

        insert into documentos (id, protocolo, titulo, tipo, conteudo, status, unidade_atual_id, criado_em, atualizado_em)
        values
            ('10000000-0000-0000-0000-000000000001', 'PROC-2026-0001', 'Plano anual de TI', 'OFICIO', 'Solicitacao de aprovacao do plano anual de TI.', 'ATIVO', '00000000-0000-0000-0000-000000000001', '2026-01-10T10:00:00Z', '2026-01-10T10:00:00Z'),
            ('10000000-0000-0000-0000-000000000002', 'PROC-2026-0002', 'Contrato de manutencao predial', 'MEMO', 'Encaminhamento para recebimento e analise do contrato.', 'ATIVO', '00000000-0000-0000-0000-000000000002', '2026-01-11T10:30:00Z', '2026-01-15T11:00:00Z'),
            ('10000000-0000-0000-0000-000000000003', 'PROC-2026-0003', 'Parecer sobre aditivo contratual', 'PARECER', 'Documento para parecer juridico e devolucao.', 'ATIVO', '00000000-0000-0000-0000-000000000004', '2026-01-12T11:00:00Z', '2026-01-17T14:20:00Z'),
            ('10000000-0000-0000-0000-000000000004', 'PROC-2026-0004', 'Pedido de compra emergencial', 'OFICIO', 'Solicitacao de compra com priorizacao imediata.', 'ATIVO', '00000000-0000-0000-0000-000000000001', '2026-01-13T09:20:00Z', '2026-01-19T13:10:00Z'),
            ('10000000-0000-0000-0000-000000000005', 'PROC-2026-0005', 'Ata da reuniao do comite gestor', 'ATA', 'Ata assinada para registro institucional.', 'ASSINADO', '00000000-0000-0000-0000-000000000002', '2026-01-14T15:00:00Z', '2026-01-20T17:30:00Z'),
            ('10000000-0000-0000-0000-000000000006', 'PROC-2026-0006', 'Relatorio consolidado do exercicio 2025', 'RELATORIO', 'Relatorio final para arquivamento institucional.', 'ARQUIVADO', '00000000-0000-0000-0000-000000000005', '2026-01-09T08:10:00Z', '2026-01-22T09:00:00Z');

        insert into tramitacoes (
            id,
            documento_id,
            unidade_origem_id,
            unidade_destino_id,
            despachante,
            despacho,
            status_recebimento,
            tramitado_em,
            recebido_em,
            recusado_em,
            justificativa_recusa
        )
        values
            ('20000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002', 'Maria Silva', 'Encaminho para recebimento e conferencia.', 'PENDENTE_RECEBIMENTO', '2026-01-15T11:00:00Z', null, null, null),
            ('20000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000004', 'Carlos Souza', 'Solicito parecer juridico sobre o aditivo.', 'RECEBIDA', '2026-01-16T16:00:00Z', '2026-01-17T14:20:00Z', null, null),
            ('20000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000003', 'Ana Lima', 'Pedido com urgencia para avaliacao tecnica.', 'RECUSADA', '2026-01-18T09:00:00Z', null, '2026-01-19T13:10:00Z', 'Necessario detalhar especificacoes tecnicas antes de receber.'),
            ('20000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000006', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000005', 'Paula Mendes', 'Encaminho para guarda definitiva.', 'RECEBIDA', '2026-01-12T10:40:00Z', '2026-01-13T08:00:00Z', null, null);

        insert into assinaturas (id, documento_id, assinado_em)
        values
            ('30000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000005', '2026-01-20T17:30:00Z'),
            ('30000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000006', '2026-01-14T09:10:00Z');
    end if;
end;
$$;
