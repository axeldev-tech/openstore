ALTER TABLE limite_stock
    ADD CONSTRAINT chk_limite_stock_no_negativos
        CHECK (
            stock_minimo >= 0
                AND stock_maximo >= 0
            );