RUN_DIR := target/run
BACKEND_JAR := main/target/main-0.1.0-SNAPSHOT.jar
BACKEND_PORT := 8080
FRONTEND_PORT := 4200

.PHONY: start stop start-back start-front stop-back stop-front

start: start-back start-front

stop: stop-front stop-back

start-back:
	@mkdir -p $(RUN_DIR)
	@if lsof -ti :$(BACKEND_PORT) >/dev/null; then echo "Backend already running on :$(BACKEND_PORT)"; exit 0; fi; \
	./mvnw -q package -DskipTests -pl main -am && \
	(nohup java -jar $(BACKEND_JAR) > $(RUN_DIR)/backend.log 2>&1 &) && \
	echo "Backend starting on http://localhost:$(BACKEND_PORT) (logs: $(RUN_DIR)/backend.log)"

start-front:
	@mkdir -p $(RUN_DIR)
	@if lsof -ti :$(FRONTEND_PORT) >/dev/null; then echo "Frontend already running on :$(FRONTEND_PORT)"; exit 0; fi; \
	(cd frontend && nohup npm start > ../$(RUN_DIR)/frontend.log 2>&1 &) && \
	echo "Frontend starting on http://localhost:$(FRONTEND_PORT) (logs: $(RUN_DIR)/frontend.log)"

stop-back:
	@pids=$$(lsof -ti :$(BACKEND_PORT)); \
	if [ -n "$$pids" ]; then kill $$pids && echo "Backend stopped"; else echo "Backend not running"; fi

stop-front:
	@pids=$$(lsof -ti :$(FRONTEND_PORT)); \
	if [ -n "$$pids" ]; then kill $$pids && echo "Frontend stopped"; else echo "Frontend not running"; fi
