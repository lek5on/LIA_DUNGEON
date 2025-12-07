(ns mire.rooms)

(def rooms (ref {}))

(defn- make-room [id desc exits]
  {:name id
   :desc desc
   :exits (ref exits)
   :inhabitants (ref #{})})

(defn- build-static-rooms []
  (let [start (make-room :start
                         "You stand at the entrance of a modest underground complex."
                         {:north :hallway :east :armory})
        hallway (make-room :hallway
                           "A torch-lit hallway stretches onward."
                           {:south :start :east :library})
        armory (make-room :armory
                          "Weapon racks line the walls."
                          {:west :start})
        library (make-room :library
                            "Shelves of brittle scrolls fill the room."
                            {:west :hallway})]
    {:start start
     :hallway hallway
     :armory armory
     :library library}))

(defn add-rooms []
  (dosync (ref-set rooms (build-static-rooms))))

(defn current [room-name]
  (@rooms room-name))
