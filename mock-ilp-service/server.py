"""
Tiny dependency-free mock replacement for the (now shut down) university
ILP-REST-Service. Serves the 4 static data endpoints the AirMedsDashboard
backend expects, from plain JSON files in ./data.
"""
import http.server
import json
import os

PORT = 9090
DATA_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "data")

ROUTES = {
    "/drones": "drones",
    "/drones-for-service-points": "drones-for-service-points",
    "/service-points": "service-points",
    "/restricted-areas": "restricted-areas",
}


class Handler(http.server.BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path == "/":
            body = b"<html><body><h1>Mock ILP-REST-Service</h1></body></html>"
            self._send(200, body, "text/html")
            return

        if self.path == "/actuator/health/livenessState":
            self._send(200, json.dumps({"status": "UP"}).encode(), "application/json")
            return

        filename = ROUTES.get(self.path)
        if filename is None:
            self._send(404, json.dumps({"error": "not found"}).encode(), "application/json")
            return

        with open(os.path.join(DATA_DIR, filename), "rb") as f:
            self._send(200, f.read(), "application/json")

    def _send(self, status, body, content_type):
        self.send_response(status)
        self.send_header("Content-Type", content_type)
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def log_message(self, format, *args):
        print(f"[mock-ilp] {self.address_string()} - {format % args}")


if __name__ == "__main__":
    server = http.server.ThreadingHTTPServer(("0.0.0.0", PORT), Handler)
    print(f"Mock ILP-REST-Service running at http://localhost:{PORT}")
    print("Routes: /drones  /drones-for-service-points  /service-points  /restricted-areas")
    server.serve_forever()
