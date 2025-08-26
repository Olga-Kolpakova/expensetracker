-- Created by Vertabelo (http://vertabelo.com)
-- Last modification date: 2025-08-10 09:50:38.077

-- tables
-- Table: account
CREATE TABLE account
(
    id          int GENERATED ALWAYS AS IDENTITY (START WITH 1) NOT NULL,
    app_user_id int                                             NOT NULL,
    amount      decimal(10, 2)                                  NOT NULL,
    CONSTRAINT account_pk PRIMARY KEY (id)
);

-- Table: app_user
CREATE TABLE app_user
(
    id      int GENERATED ALWAYS AS IDENTITY (START WITH 1) NOT NULL,
    name    varchar(50)                                     NOT NULL,
    surname varchar(50)                                     NOT NULL,
    email   varchar(100)                                    NOT NULL,
    CONSTRAINT user_ak_1 UNIQUE (email),
    CONSTRAINT app_user_pk PRIMARY KEY (id)
);

-- Table: expense
CREATE TABLE expense
(
    id                  int GENERATED ALWAYS AS IDENTITY (START WITH 1) NOT NULL,
    app_user_id         int                                             NOT NULL,
    account_id          int                                             NOT NULL,
    expense_category_id int                                             NOT NULL,
    amount              decimal(10, 2)                                  NOT NULL,
    expense_date        date                                            NULL,
    comment             varchar(255)                                    NULL,
    CONSTRAINT expense_pk PRIMARY KEY (id)
);

-- Table: expense_category
CREATE TABLE expense_category
(
    id   int GENERATED ALWAYS AS IDENTITY (START WITH 1) NOT NULL,
    name varchar(50)                                     NOT NULL,
    CONSTRAINT expense_category_ak_1 UNIQUE (name),
    CONSTRAINT expense_category_pk PRIMARY KEY (id)
);

-- foreign keys
-- Reference: account_app_user (table: account)
ALTER TABLE account
    ADD CONSTRAINT account_app_user
        FOREIGN KEY (app_user_id)
            REFERENCES app_user (id);

-- Reference: expense_account (table: expense)
ALTER TABLE expense
    ADD CONSTRAINT expense_account
        FOREIGN KEY (account_id)
            REFERENCES account (id);

-- Reference: expense_app_user (table: expense)
ALTER TABLE expense
    ADD CONSTRAINT expense_app_user
        FOREIGN KEY (app_user_id)
            REFERENCES app_user (id);

-- Reference: expense_expense_category (table: expense)
ALTER TABLE expense
    ADD CONSTRAINT expense_expense_category
        FOREIGN KEY (expense_category_id)
            REFERENCES expense_category (id);

-- End of file.

