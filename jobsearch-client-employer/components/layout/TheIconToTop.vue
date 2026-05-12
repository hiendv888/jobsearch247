<template>
  <section class="icon-wrapper" v-show="isShow">
    <a class="icon-to-top" id="icon-to-top" @click="scrollToTop">
      <div>
        <svg class="to-top-svg"
          xmlns="http://www.w3.org/2000/svg"
          xmlns:xlink="http://www.w3.org/1999/xlink"
          version="1.1"
          x="0px"
          y="0px"
          viewBox="0 0 100 100"
          xml:space="preserve"
        >
          <g>
            <g>
              <polygon
                points="50,35.7 72,58.7 66.3,64.3 50,47.3 33.7,64.3 28,58.7   "
              />
            </g>
          </g>
        </svg>
      </div>
    </a>
  </section>
</template>
<script>
export default {
  data() {
    return {
      isShow: false
    };
  },
  methods: {
    setupShow() {
      if (
        document.body.scrollTop > 90 ||
        document.documentElement.scrollTop > 90
      ) {
        this.isShow = true;
      } else {
        this.isShow = false;
      }
    },
    scrollToTop() {
      this.$helper.smoothScroll();
    }
  },
  created() {
    let that = this;
    window.addEventListener("scroll", that.setupShow, { passive: true });
  },
  mounted() {},
  watch: {}
};
</script>
<style scoped>
.icon-to-top {
  position: fixed;
  cursor: pointer;
  bottom: 30px;
  right: 25px;
  z-index: 9999;
  fill: #fff;
}
.to-top-svg {
  width: 25px;
}
.icon-to-top > div {
  display: inline-flex;
  padding: .55rem .6rem;
  background: #ff7524;
  border-radius: 100%;
  justify-content: center;
  align-items: center;
  box-shadow: 0 0 0 4px rgba(248, 137, 0, 0.2),
    0px 3px 5px -1px rgba(0, 0, 0, 0.2), 0px 6px 10px 0px rgba(0, 0, 0, 0.14),
    0px 1px 18px 0px rgba(0, 0, 0, 0.12);
}
.icon-to-top > div:hover {
  background: #cb4b00;
}
.icon-to-top > div > span {
  color: white;
  font-size: 14px;
}
</style>
