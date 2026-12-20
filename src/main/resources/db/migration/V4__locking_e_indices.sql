ALTER TABLE mesas ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE pedido_itens ADD COLUMN version BIGINT NOT NULL DEFAULT 0;


CREATE INDEX idx_pedido_itens_data_pronto ON pedido_itens(data_pronto);
CREATE INDEX idx_pagamentos_data_pagamento ON pagamentos(data_pagamento);

CREATE UNIQUE INDEX uq_pagamento_aprovado_por_pedido
    ON pagamentos(pedido_id) WHERE status = 'APROVADO';