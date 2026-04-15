# Android Banking Challenge Brief

## Goal
Build a mobile banking app in Android using Kotlin.

## Functional requirements

### Login
- Show username input, password input, and login button
- Inputs must reject emojis / unsupported special characters
- On login, call `iniciarSesion`
- Simulate a 3-second fullscreen loader
- On success, navigate to the next screen
- On error, show: "Usuario y/o contraseña incorrectos"
- Session must expire after 2 minutes without using a timer
- Valid credentials:
  - userTest1 / passTest1
  - User@test / TestPass_
  - user123& / 123456

### Home - Accounts
- On screen start, call `obtenerCuentas`
- Simulate a 3-second fullscreen loader
- Support pull to refresh using `actualizarCuentas`
- On success, show account list

### Accounts error handling
- On initial load error:
  - clear list
  - show inline item: "No se pudo obtener las cuentas"
  - show dialog: "Ha ocurrido un error, vuelve a intentarlo."
  - dialog button: "Reintentar", which retries the request

- On refresh error:
  - show dialog: "Vuelve a intentarlo"
  - dialog button: "Aceptar"
  - clear list
  - show inline item: "No se han podido cargar las cuentas, inténtelo de nuevo."

### Account detail
- Tapping an account opens "Detalle de cuenta"
- Use selected account data in detail screen
- Support sharing account number
- Call `obtenerMovimientos`
- Simulate a 3-second fullscreen loader
- On success, show movements list

## Service assumptions
- Services may be implemented as mocks / fakes:
  - `iniciarSesion`
  - `obtenerCuentas`
  - `actualizarCuentas`
  - `obtenerMovimientos`

## Constraints
- Do not implement the BottomNavigationView shown in the sample image as a required part of the challenge

## Delivery notes
- Create a private GitHub repository
- Add the requested collaborators:
  - kennycortez289@gmail.com
  - arthuro.cueva@gmail.com
  - dvierazegarra@gmail.com
- Use of Jetpack Compose is valued
- Use of Jetpack libraries is valued
- Good practices are expected
- Clean Architecture / code is valued if well explained
- README must explain implementation and why the chosen pattern was used