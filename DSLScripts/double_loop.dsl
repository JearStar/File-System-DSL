SET VAR dir1 DIR {{DIR1}};
SET VAR dir2 DIR {{DIR2}};

FOR VAR X IN VAR dir1 DO
    FOR VAR Y IN VAR dir2 DO
        MOVE VAR Y VAR dir1;
    END;
END;
