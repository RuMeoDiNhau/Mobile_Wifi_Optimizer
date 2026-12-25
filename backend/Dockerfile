FROM node:24-alpine
WORKDIR /srv/wlo
RUN mkdir -p /srv/wlo/data && chown -R node:node /srv/wlo
COPY server.mjs ./
ENV WLO_HOST=0.0.0.0 PORT=8080 WLO_DATA_FILE=/srv/wlo/data/events.json
USER node
EXPOSE 8080
CMD ["node", "server.mjs"]
