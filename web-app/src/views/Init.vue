<template>
  <div class="login-box">
    <div>
      <div class="box-header">
        <img class="logo" src="../assets/logo.svg" alt=""/>
        <div class="box-header-t">系统初始化</div>
      </div>
      <div class="title">Warehouse Management 仓储管理系统 - 系统初始化</div>
      <a-input
          v-model="form.username"
          size="large"
          style="margin-top: 10px"
          class="input"
          placeholder="用户名">
        <a-icon slot="prefix" type="user"/>
      </a-input>
      <a-input-password
          v-model="form.password"
          size="large"
          class="input"
          placeholder="密码">
        <a-icon slot="prefix" type="lock"/>
      </a-input-password>
      <a-button :loading="submitLoading" class="submit-btn" type="primary" @click="submitLogin">
        初始化系统
      </a-button>
      <div class="des">仓储管理系统 - Copyright 刘浩杰</div>
    </div>
  </div>
</template>

<script>
import {Init, IsInit} from "../api/admin";

export default {

  data() {
    return {
      spinning: true,
      sendLoading: false,
      submitType: '2', //1账号登录 2邮箱登录
      submitLoading: false,
      form: {
        username: '',
        password: '',
      },
    }
  },

  mounted() {
    IsInit().then((res) => {
      if (res.data) this.$router.push('/login')
    })
  },

  methods: {

    submitLogin() {
      if (!this.checkForm()) return
      this.submitLoading = true
      Init(this.form).then((res) => {
        this.submitLoading = false
        if (res.status) this.$router.push('/login')
      }).catch(() => {
        this.submitLoading = false
      })
    },

    checkForm() {
      if (!this.form.username || this.form.username.trim().length < 3) {
        this.$message.error('用户名至少 3 位')
        return false
      }
      if (!this.form.password || this.form.password.length < 5) {
        this.$message.error('密码至少 5 位')
        return false
      }
      return true
    },

  }

}
</script>

<style scoped>

body {
  background: #000000 !important;
}

>>> .ant-tabs-bar {
  border-bottom: none !important;
}

>>> .ant-btn-primary {
  border-color: #5a84fd;
}

.login-box {
  width: 350px;
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
}

.box-header {
  display: flex;
}

.box-header-t {
  font-weight: bolder;
  font-size: 30px;
  letter-spacing: 1px;
}

.logo {
  width: 44px;
  height: 44px;
  margin-right: 20px;
  margin-left: 43px;
}

>>> .ant-tabs-nav {
  width: 350px;
}

>>> .ant-tabs-ink-bar {
  left: 52px;
}

>>> .ant-input-affix-wrapper .ant-input {
  font-size: 12px !important;
}

.title {
  color: #91949c;
  padding-top: 15px;
  padding-bottom: 35px;
  font-size: 13px;
  text-align: center;
}

.input {
  margin-bottom: 25px;
  font-size: 10px;
}

.code-btn {
  height: 40px;
  margin-left: 30px;
}

.submit-btn {
  letter-spacing: 2px;
  background: #5a84fd;
  width: 100%;
  height: 45px;
}

.des {
  padding-top: 25px;
  font-size: 13px;
  text-align: center;
  color: #91949c;
  letter-spacing: 2px;
}
</style>
