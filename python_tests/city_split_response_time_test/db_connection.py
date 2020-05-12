import psycopg2
from sshtunnel import SSHTunnelForwarder


class DbConnection:
    def __init__(self):
        self.tunnel = self.create_ssh_tunnel()
        self.connection = self.create_db_connection()

    @staticmethod
    def create_ssh_tunnel():
        tunnel = SSHTunnelForwarder(
            ("37.17.49.228", 33322),
            ssh_username="prytvinsky",
            ssh_private_key="/Users/imac/.ssh/id_rsa",
            ssh_private_key_password="",
            remote_bind_address=("localhost", 5432),
            local_bind_address=("localhost", 57432), # could be any available port
        )
        return tunnel

    def create_db_connection(self):
        self.tunnel.start()
        connection = psycopg2.connect(
            database="gis",
            user="gis",
            password="",
            host=self.tunnel.local_bind_host,
            port=self.tunnel.local_bind_port,
        )
        return connection

    def execute_sql_queries(self, queries):
        cursor = self.connection.cursor()
        for i in queries:
            cursor.execute(i)
            self.connection.commit()
        self.connection.close()
        self.tunnel.stop()
