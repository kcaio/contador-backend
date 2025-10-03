(ns contador-backend.database
  (:require [datomic.client.api :as d])
  (:import [java.util UUID]))

; ===== CONFIGURAÇÃO DO CLIENTE DATOMIC =====
(def client (d/client {:server-type :dev-local
                       :storage-dir  "C:\\Users\\caio-\\.datomic\\data"
                       :system "contador-backend"}))

; ===== DEFINIÇÃO DO SCHEMA =====
(def contador-schema
  [{:db/ident :contador/id
    :db/valueType :db.type/uuid
    :db/unique :db.unique/identity
    :db/cardinality :db.cardinality/one
    :db/doc "ID único do contador"}

   {:db/ident :contador/nome
    :db/valueType :db.type/string
    :db/cardinality :db.cardinality/one
    :db/doc "Nome do contador (A ou B)"}

   {:db/ident :contador/valor
    :db/valueType :db.type/long
    :db/cardinality :db.cardinality/one
    :db/doc "Valor atual do contador"}

   {:db/ident :contador/ativo
    :db/valueType :db.type/boolean
    :db/cardinality :db.cardinality/one
    :db/doc "Indica se este é o contador ativo no momento"}])

;; ===== FUNÇÕES DE INICIALIZAÇÃO =====
(defn criar-conexao! []
  (d/create-database client {:db-name "contadores-db"})
  (let
    [conn
     (d/connect client {:db-name "contadores-db"})]
    (d/transact conn contador-schema)
    conn))

(defn inicializar-contadores! [conn]
  (let [contadores-existem? (seq (d/q '[:find ?e
                                        :where [?e :contador/nome]]
                                      (d/db conn)))]
    (when (empty? contadores-existem?)
      (d/transact conn {:tx-data [{:db/id "contadorA"
                          :contador/id (UUID/randomUUID)
                          :contador/nome "A"
                          :contador/valor 0
                          :contador/ativo true}
                         {:db/id "contadorB"
                          :contador/id (UUID/randomUUID)
                          :contador/nome "B"
                          :contador/valor 0
                          :contador/ativo false}]}))))

; ===== FUNÇÕES DE CONSULTA =====
(defn buscar-contadores [db]
  (d/q '[:find ?nome ?valor ?ativo
         :where [?e :contador/nome ?nome]
         [?e :contador/valor ?valor]
         [?e :contador/ativo ?ativo]]
       db))

(defn buscar-contador-por-nome [db nome]
  (d/q '[:find ?valor ?ativo
         :in $ ?nome
         :where [?e :contador/nome ?nome]
         [?e :contador/valor ?valor]
         [?e :contador/ativo ?ativo]]
       db nome))

(defn buscar-contador-ativo [db]
  (d/q '[:find ?nome
         :where [?e :contador/ativo true]
         [?e :contador/nome ?nome]]
       db))

; ===== FUNÇÕES DE ATUALIZAÇÃO =====
(defn incrementar-contador! [conn nome]
  (let [db (d/db conn)
        [valor-atual] (first (buscar-contador-por-nome db nome))]
    (when valor-atual
      (d/transact conn {:tx-data [{:contador/nome nome
                          :contador/valor (inc valor-atual)}]}))))

(defn resetar-contador! [conn nome]
  (d/transact conn {:tx-data [{:contador/nome nome
                      :contador/valor 0}]}))

(defn alternar-contador-ativo! [conn novo-ativo]
  (println "====ALTERANDO CONTADOR====")
  (let [db (d/db conn)
        contadores (d/q '[:find ?nome
                          :where [?e :contador/nome ?nome]]
                        db)]
    (println "====Contadores encontrados para desativar:" contadores)
    @(d/transact conn (concat
                        (mapv (fn [[nome]]
                                {:contador/nome nome
                                 :contador/ativo false})
                              contadores)
                        [{:contador/nome novo-ativo
                          :contador/ativo true}]))))