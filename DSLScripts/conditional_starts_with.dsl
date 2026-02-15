SET VAR source_dir DIR {{SOURCE_DIR}};
SET VAR dest_dir DIR {{DEST_DIR}};

FOR VAR X IN VAR source_dir DO
    MOVE VAR X VAR dest_dir IF STARTS_WITH {{PATTERN}};
END;
