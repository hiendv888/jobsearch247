<template>
  <section class="top-nav-menu-wrapper">
    <MenuDesktop class="menu-on-desktop"/>
    <MenuMobile class="menu-on-mobile"/>
  </section>
</template>
<script>
import MenuDesktop from "./TheMenuDesktop";
import MenuMobile from "./TheMenuMobile";

export default {
  components: {
    MenuDesktop,
    MenuMobile
  },
  data() {
    return {};
  },
  methods: { },
  computed: {},
  created() {},
  mounted() {},
  watch: { }
};
</script>
<style scoped>
@media(max-width: 1023px) {
  .menu-on-desktop {
    display: none;
  }
}
@media(min-width: 1024px) {
  .menu-on-mobile {
    display: none;
  }
}
</style>
