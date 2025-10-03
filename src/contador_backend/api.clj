(ns contador-backend.api
  (:require [compojure.core :refer :all]
            [compojure.route :as route]
            [ring.middleware.json :as middleware]
            [contador-backend.database :as db]
            [datomic.client.api :as d]))

; Estado global da conexão com o Datomic
(def conn (atom nil))

(defroutes app-routes
           (GET "/contadores" []
             (let [database (d/db @conn)
                   contadores (db/buscar-contadores database)]
               {:status 200
                :body {:contadores (mapv (fn [[nome valor ativo]]
                                           {:nome nome
                                            :valor valor
                                            :ativo ativo})
                                         contadores)}}))


           (POST "/incrementar" {:keys [body]}
             (let [nome (:contador body)]
               (db/incrementar-contador! @conn nome)
               {:status 200
                :body {:mensagem (str "Contador " nome " incrementado")}}))


           (POST "/resetar" {:keys [body]}
             (let [nome (:contador body)]
               (db/resetar-contador! @conn nome)
               {:status 200
                :body {:mensagem (str "Contador " nome " resetado")}}))


           (POST "/alternar-ativo" {:keys [body]}
             (let [novo-ativo (:contador body)]
               (db/alternar-contador-ativo! @conn novo-ativo)
               (println "====INICIANDO ALTERAR-CONTADOR-ATIVO====")
               {:status 200
                :body {:mensagem (str "Contador " novo-ativo " ativado")}}))


           (GET "/" []
             {:status 200
              :body {:mensagem "API de Contadores funcionando!"}})


           (route/not-found {:status 404
                             :body {:erro "Endpoint não encontrado"}}))

; Aplicação Ring com middlewares
(def app
  (-> app-routes
      (middleware/wrap-json-body {:keywords? true})
      (middleware/wrap-json-response)))

; Função para inicializar a API
(defn iniciar-api! []
  (reset! conn (db/criar-conexao!))
  (db/inicializar-contadores! @conn)
  (println "✅ API inicializada e banco de dados configurado!"))