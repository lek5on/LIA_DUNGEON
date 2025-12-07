(ns mire.commands
  (:require [clojure.string :as str]
            [mire.rooms :as rooms]
            [mire.player :as player]))

(defn- move-between-refs [obj from to]
  (alter from disj obj)
  (alter to conj obj))

(defn look []
  (let [room @player/*current-room*
        exits (->> @(:exits room) keys (map name) sort (str/join ", "))
        others (disj @(:inhabitants room) player/*name*)]
    (str (:desc room)
         (when (seq exits) (str "\nExits: " exits))
         (when (seq others)
           (str "\nAlso here: " (->> others sort (str/join ", ")))))))

(defn move [direction]
  (let [dir (keyword (str/lower-case direction))]
    (dosync
     (let [target-name ((:exits @player/*current-room*) dir)
           target (when target-name (rooms/current target-name))]
       (if target
         (do (move-between-refs player/*name*
                                (:inhabitants @player/*current-room*)
                                (:inhabitants target))
             (ref-set player/*current-room* target)
             (look))
         "You can't go that way.")))))

(defn help []
  "Commands: look, move <dir>, help, quit")

(def commands
  {"look" (fn [& _] (look))
   "move" (fn [direction & _]
             (if direction
               (move direction)
               "Move where?"))
   "north" (fn [& _] (move "north"))
   "south" (fn [& _] (move "south"))
   "east" (fn [& _] (move "east"))
   "west" (fn [& _] (move "west"))
   "help" (fn [& _] (help))})

(defn execute [input]
  (let [[command & args] (str/split input #"\s+")
        action (get commands command)]
    (if action
      (apply action args)
      (str "Unknown command: " command ". Type 'help' for assistance."))))
