import flet as ft
import requests

API_URL = "http://localhost:8080/api/user/login"  # เปลี่ยน URL ตาม backend ของคุณ

class LoginPage(ft.View):
    def __init__(self, page: ft.Page):
        super().__init__("/")
        self.page = page
        self.username = ft.TextField(label="Username", width=300)
        self.password = ft.TextField(label="Password", width=300, password=True, can_reveal_password=True)
        self.login_button = ft.ElevatedButton("Login", on_click=self.login)
        self.register_link = ft.TextButton("Register", on_click=lambda e: self.page.go("/register"))

        self.controls = [
            ft.Container(
                content=ft.Column(
                    [
                        ft.Text("Login", size=24, weight="bold"),
                        self.username,
                        self.password,
                        self.login_button,
                        self.register_link,
                    ],
                    alignment="center",  # แนวตั้ง
                    horizontal_alignment="center",  # แนวนอนใน column
                ),
                alignment=ft.alignment.center,  # จัด column ให้อยู่กลางหน้าจอ
                expand=True,  # ให้ container ขยายเต็มจอ
            )
        ]


    def login(self, e):
        data = {
            "username": self.username.value,
            "password": self.password.value
        }

        try:
            response = requests.post(API_URL, json=data)
            if response.status_code == 200:
                res_json = response.json()
                token = res_json.get("token")
                username = res_json.get("username")
                print(res_json)

                # จำ token และชื่อผู้ใช้
                self.page.client_storage.set("token", token)
                self.page.client_storage.set("username", username)

                self.page.snack_bar = ft.SnackBar(ft.Text("Login successful"))
                self.page.snack_bar.open = True
                self.page.go("/dashboard")

            else:
                self.page.snack_bar = ft.SnackBar(ft.Text("Invalid username or password"))
                self.page.snack_bar.open = True

        except Exception as ex:
            self.page.snack_bar = ft.SnackBar(ft.Text(f"Error: {ex}"))
            self.page.snack_bar.open = True

        self.page.update()
