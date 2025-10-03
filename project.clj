(defproject contador-backend "0.1.0-SNAPSHOT"
  :description "Backend para sistema de contadores com Datomic"
  :url "http://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.11.1"]
                 ;; Web server
                 [ring/ring-core "1.9.6"]
                 [ring/ring-jetty-adapter "1.9.6"]
                 [compojure "1.7.0"]
                 [ring/ring-json "0.5.1"]
                 ;; Datomic Dev Local
                 [com.datomic/dev-local "1.0.243"]
                 ;; JSON
                 [cheshire "5.11.0"]
                 ;; CORS
                 [ring-cors "0.1.13"]
                 [commons-io/commons-io "2.13.0"]]
  :main ^:skip-aot contador-backend.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})