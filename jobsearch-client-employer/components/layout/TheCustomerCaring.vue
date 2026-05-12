<template>
  <section>
    <div class="customer-caring-title primary-color">TƯ VẤN & KINH DOANH</div>
    <div class="customer-caring-content-wrapper">
      <div class="customer-caring-content flex">
        <div class="customer-caring-item">
          <p class="item-name">Ms Việt Trinh</p>
          <div class="flex">
            <img class="phone-icon" src="img/phone-icon.svg" />
            <span class="item-title">SĐT / Zalo&nbsp;:&nbsp;</span>
            <span class="item-value">037 3498 066</span>
          </div>
          <div class="flex">
            <img class="email-icon" src="img/email-icon.svg" /><span
              class="item-title"
              >Email&nbsp;:&nbsp;</span
            >
            <span class="item-value">viettrinh@yotel.vn</span>
          </div>
        </div>
        <div class="customer-caring-item">
          <p class="item-name">Ms Thị Mỹ</p>
          <div class="flex">
            <img class="phone-icon" src="img/phone-icon.svg" />
            <span class="item-title">SĐT / Zalo&nbsp;:&nbsp;</span>
            <span class="item-value">037 3498 066</span>
          </div>
          <div class="flex">
            <img class="email-icon" src="img/email-icon.svg" /><span
              class="item-title"
              >Email&nbsp;:&nbsp;</span
            >
            <span class="item-value">thimy@yotel.vn</span>
          </div>
        </div>
      </div>
      <div class="customer-caring-end">
        <div class="customer-caring-end__title">
          Vui lòng để lại SĐT để được tư vấn
        </div>
        <div class="customer-caring-end__content">
          <input
            class="customer-phone"
            type="text"
            placeholder="Nhập SĐT của bạn"
          />
          <button type="button" class="btn-require">Gửi yêu cầu</button>
        </div>
      </div>
    </div>
  </section>
</template>
<script>
export default {
  data() {
    return {
      isShow: false
    };
  },
  methods: {},
  created() {},
  mounted() {},
  watch: {}
};
</script>
<style scoped>
.customer-caring-title {
  font-size: 0.9em;
  font-weight: 600;
}
.customer-caring-content {
  margin-top: 20px;
}
.customer-caring-item {
  line-height: 1.65;
}
.customer-caring-item .flex {
  align-items: flex-end;
}
.customer-caring-content .customer-caring-item:nth-child(2) {
  margin-left: 20px;
}
.phone-icon,
.email-icon {
  width: 16px;
}
.item-title {
  font-size: 0.9em;
  color: var(--text-thin-color);
  margin-left: 8px;
}
.item-name {
  font-size: 0.9em;
  font-weight: 600;
  margin-bottom: 10px;
}
.item-name .flex {
  align-items: flex-end;
}
.item-value {
  font-size: 0.9em;
}
.customer-caring-end {
  margin-top: 15px;
  border-top: 1px solid #d0d0d0;
  padding-top: 10px;
}
.customer-caring-end__title {
  font-size: 0.85em;
}
.customer-caring-end__content {
  margin-top: 7px;
}
.customer-phone {
  padding: 5px 7px;
  line-height: 1;
  border: 1px solid #cacaca;
  transition: all 0.2s;
}
.customer-phone:focus {
  border-color: var(--primary-color) !important;
}
.btn-require {
  background: var(--primary-color);
  color: #fff;
  letter-spacing: 1px;
  padding: 7px 10px;
  border-radius: 3px;
  white-space: nowrap;
  margin-left: 5px;
}
@media (max-width: 768px) {
  .customer-caring-content {
    flex-direction: column;
  }
  .item-name {
    margin-bottom: 5px;
  }
  .customer-caring-content .customer-caring-item:nth-child(2) {
    margin-left: 0;
    margin-top: 10px;
  }
}
@media (max-width: 520px) {
  .customer-phone {
    padding: 7px;
    max-width: 160px;
  }
  .btn-require {
    margin-left: 5px;
    padding: 10px;
  }
  .customer-caring-end__content {
    display: flex;
  }
  .customer-caring-item {
    line-height: 1.5;
  }
  .customer-caring-content {
    margin-top: 15px;
  }
  .customer-caring-content .customer-caring-item:nth-child(2) {
    margin-top: 7px;
  }
}
</style>
