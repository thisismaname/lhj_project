<template>
  <div class="main">
    <div class="title">安全设置</div>
    <a-spin size="large" :spinning="spinning">
      <div>
        <a class="item-title" type="link">登录账号</a>
        <a-button class="btn" @click="openPassword" type="link">修改密码</a-button>
        <p class="des">用户名：{{ details.username || '-' }}</p>
        <p class="des">密码以 BCrypt 哈希形式存储，系统中不可查看</p>
        <a-divider/>
      </div>
      <div>
        <a class="item-title" type="link">个人信息</a>
        <a-button class="btn" @click="openProfile" type="link">修改</a-button>
        <p class="des">姓名：{{ details.name || '-' }}</p>
        <p class="des">联系方式：{{ details.phone || '-' }}</p>
        <p class="des">绑定邮箱：{{ details.email || '未绑定' }}</p>
        <a-divider/>
      </div>
    </a-spin>

    <a-modal
        title="密码修改"
        :visible="passwordVisible"
        @ok="submitPassword"
        @cancel="passwordVisible = false"
    >
      <a-form-model :model="form">
        <a-form-model-item label="新密码">
          <a-input-password v-model="form.password" placeholder="至少 5 位"/>
        </a-form-model-item>
      </a-form-model>
    </a-modal>

    <a-modal
        title="个人信息修改"
        :visible="profileVisible"
        @ok="submitProfile"
        @cancel="profileVisible = false"
    >
      <a-form-model :model="form">
        <a-form-model-item label="姓名">
          <a-input v-model="form.name"/>
        </a-form-model-item>
        <a-form-model-item label="联系方式">
          <a-input v-model="form.phone"/>
        </a-form-model-item>
        <a-form-model-item label="绑定邮箱">
          <a-input v-model="form.email"/>
        </a-form-model-item>
      </a-form-model>
    </a-modal>
  </div>
</template>

<script>
import {SaveAdmin} from "@/api/admin";

export default {
  name: "Me",

  data() {
    return {
      form: {},
      passwordVisible: false,
      profileVisible: false,
      spinning: false,
    }
  },

  computed: {
    details() {
      return this.$store.state.user.details || {}
    }
  },

  mounted() {
    this.load()
  },

  methods: {

    load() {
      this.spinning = true
      setTimeout(() => {
        this.spinning = false
      }, 500)
    },

    openPassword() {
      this.form = {}
      this.passwordVisible = true
    },

    openProfile() {
      // 复制一份再编辑，未保存时不影响 store 中的登录信息
      this.form = {...this.details}
      this.profileVisible = true
    },

    submitPassword() {
      if (!this.form.password || this.form.password.length < 5) {
        this.$message.error('密码至少 5 位')
        return
      }
      this.save({id: this.details.id, password: this.form.password}, '密码修改成功')
      this.passwordVisible = false
    },

    submitProfile() {
      this.save({
        id: this.details.id,
        name: this.form.name,
        phone: this.form.phone,
        email: this.form.email
      }, '个人信息修改成功')
      this.profileVisible = false
    },

    save(data, msg) {
      SaveAdmin(data).then((res) => {
        if (res.status) {
          this.$message.success(msg)
          this.$store.commit('user/saveLoginUser', res.data)
        }
      })
    },

  }

}
</script>

<style scoped>
.main {
  background: #ffffff;
  padding: 50px 70px;
}

.title {
  letter-spacing: 1px;
  font-size: 20px;
  font-weight: bolder;
  color: #000000;
  margin-bottom: 30px;
}

.btn {
  float: right;
}

.item-title {
  color: rgba(0, 0, 0, .8);
  line-height: 35px;
}

.item-title:hover {
  color: #5a84fd;
}

.des {
  color: rgba(0, 0, 0, .5);
  margin-bottom: 4px;
}
</style>
