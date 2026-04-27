# language: es
Característica: Login en SauceDemo
  Como usuario registrado en SauceDemo
  Quiero poder iniciar sesión con mis credenciales
  Para acceder al inventario de productos

  Escenario: Login exitoso con usuario estándar
    Dado que el usuario está en la página de login de SauceDemo
    Cuando ingresa el usuario "standard_user" y la contraseña "secret_sauce"
    Entonces debería ver la página de inventario de productos con título "Products"
