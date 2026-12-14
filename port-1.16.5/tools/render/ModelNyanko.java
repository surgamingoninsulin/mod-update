    private void renderScales(EntityNyanko e) {
        if (isChild) { // kitten: big head, small body
            head.renderScale(0.75F, 0.75F, 0.75F, 0.0F, 10.0F, 4.0F);
            for (JPart p : new JPart[]{neck, body, body2, tail1, tail2, tail3, tail4, backleftleg, backrightleg, frontleftleg, frontrightleg, bell})
                p.renderScale(0.5F, 0.5F, 0.5F, 0.0F, 24.0F, 0.0F);
        }
    }
