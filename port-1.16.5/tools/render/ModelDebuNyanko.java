    private void renderScales(EntityDebuNyanko e) {
        JPart[] all = {head, body, leg1, leg2, leg3, leg4, tail, bell};
        for (JPart p : all) p.showModel = true;
        boolean sit = e.isSittingPose();
        if (isChild) {
            if (sit && e.getSitMode() == 1) for (JPart p : all) p.renderScale(2.5F / 3.0F, 1.0F / 3.0F, 1.5F / 3.0F, 0.0F, 24.0F, 0.0F);
            else for (JPart p : all) p.renderScale(0.5F, 0.5F, 0.5F, 0.0F, 24.0F, 0.0F);
        } else if (sit && e.getSitMode() == 1) { // flat as a rug
            body.renderScale(1.5F, 0.5F, 1.0F, 0.0F, 0.0F, 0.0F);
            head.renderScale(1.5F, 0.6F, 1.0F, 0.0F, 0.0F, 0.0F);
        } else if (sit && e.getSitMode() == 10) { // in the pot: only the head shows
            for (JPart p : all) p.showModel = false;
            head.showModel = true;
            head.renderScale(0.9F, 0.9F, 1.6F, 0.0F, 0.0F, 0.0F);
        }
    }
