import flet as ft
import requests

API_URL = "http://localhost:8080/api/user/register"  # endpoint ของ Spring Boot

class RegisterPage(ft.View):
    def __init__(self, page: ft.Page):
        super().__init__("/register")

        self.page = page
        self.username = ft.TextField(label="Username", width=300)
        self.email = ft.TextField(label="Email", width=300)
        self.password = ft.TextField(label="Password", width=300, password=True, can_reveal_password=True)
        self.confirm = ft.TextField(label="Confirm Password", width=300, password=True, can_reveal_password=True)

        self.snack_bar=ft.SnackBar(ft.Text(""),open=False)


        self.register_button = ft.ElevatedButton("Register", on_click=self.register)
        self.login_link = ft.TextButton("Back to Login", on_click=lambda e: self.page.go("/"))

        self.controls = [
            ft.Column(
                [
                    ft.Text("Register", size=24, weight="bold"),
                    self.username,
                    self.email,
                    self.password,
                    self.confirm,
                    self.register_button,
                    self.login_link,
                ],
                alignment="center",
                horizontal_alignment="center",
            )
        ]

    def register(self, e):
        if self.password.value != self.confirm.value:
            self.page.snack_bar = ft.SnackBar(ft.Text("Password do not match! "),open=True)
            self.page.update()
            return
        if not  self.username.value or not self.email.value or not self.password.value:
            self.page.snack_bar = ft.SnackBar(ft.Text("Please fill all required fields"),open=True)
            self.page.update()
            return
        self.page.snack_bar = ft.SnackBar(ft.Text("Registering..."),open=True)
        self.page.update()
        try:
            response = requests.post(API_URL, json={
                "username": self.username.value,
                "email": self.email.value,
                "password": self.password.value
            })
            if response.status_code == 200:
                self.page.snack_bar = ft.SnackBar(ft.Text("Register successful"),open=True)
                self.page.update()
                self.page.go("/")
            else:
                self.page.snack_bar = ft.SnackBar(ft.Text("Register failed"),open=True)
                self.page.update()
        except Exception as e:
            self.page.snack_bar = ft.SnackBar(ft.Text(f"Error: {e}"),open=True)
            self.page.update()



