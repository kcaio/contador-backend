(ns contador-backend.core
  (:require [ring.adapter.jetty :as jetty]
            [contador-backend.api :as api]
            [ring.middleware.cors :refer [wrap-cors]]))

; Função principal
(defn -main
  [& args]
  (api/iniciar-api!)
  (println "Iniciando servidor backend na porta 3000")
  (jetty/run-jetty
    (wrap-cors
      (fn [request] (api/app request))
      :access-control-allow-origin [#"http://localhost:9500"]
      :access-control-allow-methods [:get :post :put :delete :options]
      :access-control-allow-headers ["accept"
                                     "accept-encoding"
                                     "accept-language"
                                     "authorization"
                                     "content-type"
                                     "origin"])
    {:port 3000
     :join? false}))