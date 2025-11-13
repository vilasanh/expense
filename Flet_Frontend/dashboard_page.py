import flet as ft
import requests

USER_INFO_URL = "http://localhost:8080/api/user/me"
ALL_USERS_URL = "http://localhost:8080/api/user/all"

class DashboardPage(ft.View):
    def __init__(self, page: ft.Page):
        super().__init__("/dashboard")
        self.page = page
        self.token = self.page.client_storage.get("token")

        if not self.token:
            self.page.go("/")
            return

        self.username = self.page.client_storage.get("username") or "Guest"
        self.user_table = ft.DataTable(
            columns=[
                ft.DataColumn(ft.Text("ID")),
                ft.DataColumn(ft.Text("Username")),
                ft.DataColumn(ft.Text("Email")),
                ft.DataColumn(ft.Text("Role")),
            ],
            rows=[],
        )

        self.controls = [
            ft.Column(
                [
                    ft.Text(f"Welcome, {self.username} 🎉", size=24, weight="bold"),
                    ft.Row(
                        [
                            ft.ElevatedButton("Refresh Users", on_click=self.load_all_users),
                            ft.ElevatedButton("Transactions", on_click=lambda e: self.page.go("/transactions")),
                            ft.ElevatedButton("Logout", on_click=self.logout),
                        ],
                        alignment="center",
                        spacing=10
                    ),
                    self.user_table,
                ],
                alignment="center",
                horizontal_alignment="center",
                scroll=ft.ScrollMode.AUTO,
            )
        ]

        self.load_user_info()
        self.load_all_users(None)

    def load_user_info(self):
        headers = {"Authorization": f"Bearer {self.token}"}
        try:
            res = requests.get(USER_INFO_URL, headers=headers)
            if res.status_code == 200:
                user_data = res.json()
                self.username = user_data.get("username", self.username)
            elif res.status_code == 401:
                self.session_expired()
        except Exception as ex:
            print("Error fetching user info:", ex)

    def load_all_users(self, e):
        headers = {"Authorization": f"Bearer {self.token}"}
        try:
            res = requests.get(ALL_USERS_URL, headers=headers)
            if res.status_code == 200:
                users = res.json()
                self.user_table.rows.clear()
                for u in users:
                    self.user_table.rows.append(
                        ft.DataRow(
                            cells=[
                                ft.DataCell(ft.Text(str(u.get("id", "")))),
                                ft.DataCell(ft.Text(u.get("username", ""))),
                                ft.DataCell(ft.Text(u.get("email", ""))),
                                ft.DataCell(ft.Text(", ".join(u.get("roles", []))) if u.get("roles") else ft.Text("-")),
                            ]
                        )
                    )
                self.page.update()
            elif res.status_code == 401:
                self.session_expired()
        except Exception as ex:
            print("Error loading users:", ex)

    def session_expired(self):
        self.page.snack_bar = ft.SnackBar(ft.Text("Session expired. Please login again."))
        self.page.snack_bar.open = True
        self.page.client_storage.remove("token")
        self.page.client_storage.remove("username")
        self.page.go("/")

    def logout(self, e):
        self.page.client_storage.remove("token")
        self.page.client_storage.remove("username")
        self.page.go("/")
