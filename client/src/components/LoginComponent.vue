<template>
  <h2>Login</h2>
  <div class="wrapper">
    <InputText
      name="username"
      placeholder="Name"
      autocomplete="username"
      @keyup.enter="onStartLogin"
      v-model="loginModel"
      class="full-width"
    />
    <InputText
      name="password"
      type="password"
      placeholder="Password"
      autocomplete="password"
      @keyup.enter="onStartLogin"
      v-model="passwordModel"
      class="full-width"
    />

    <Message
      v-if="errorMessage"
      severity="error"
      class="full-width"
    >
      {{ errorMessage }}
    </Message>
    <Button
      @click="onStartLogin"
      class="full-width"
    >
      Login
    </Button>
  </div>
</template>

<script setup lang="ts">
import { isLoggedIn, login } from '@/services/LoginService'
import Button from 'primevue/button'
import InputText from 'primevue/inputtext'
import { ref } from 'vue'
import router from '@/router'
import Message from 'primevue/message'

const emits = defineEmits(['logged-in'])
const loginModel = ref('')
const passwordModel = ref('')
const errorMessage = ref('')

async function onStartLogin() {
  errorMessage.value = ''
  const loginResponseError = await login(loginModel.value, passwordModel.value)
  if (loginResponseError) {
    errorMessage.value = loginResponseError
    return
  }
  if (isLoggedIn()) {
    emits('logged-in')
    const redirectPath = sessionStorage.getItem('redirectAfterLogin')
    if (redirectPath) {
      sessionStorage.removeItem('redirectAfterLogin')

      router.replace(redirectPath)
    } else {
      router.push('gameGroups')
    }
  }
}
</script>

<style scoped lang="css">
.wrapper {
  display: flex;
  flex-direction: column;
  flex-wrap: wrap;
  gap: 4px;
  width: 250px;
}

.full-width {
  width: 100%;
}
</style>
